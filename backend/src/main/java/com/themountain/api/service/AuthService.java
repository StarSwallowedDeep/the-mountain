package com.themountain.api.service;

import com.themountain.api.auth.JwtUtil;
import com.themountain.api.dto.auth.AdminLoginResponse;
import com.themountain.api.dto.auth.LoginRequest;
import com.themountain.api.dto.auth.LoginResponse;
import com.themountain.api.dto.auth.MeResponse;
import com.themountain.api.dto.auth.SignupRequest;
import com.themountain.api.dto.auth.UpdatePasswordRequest;
import com.themountain.api.dto.auth.UpdateProfileRequest;
import com.themountain.api.entity.DimCustomer;
import com.themountain.api.entity.DimEmployee;
import com.themountain.api.entity.FactCustomerActivity;
import com.themountain.api.entity.SysLoginAccount;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.exception.DormantAccountException;
import com.themountain.api.repository.DimCustomerRepository;
import com.themountain.api.repository.DimEmployeeRepository;
import com.themountain.api.repository.FactCustomerActivityRepository;
import com.themountain.api.repository.SysLoginAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final DimCustomerRepository customerRepo;
    private final SysLoginAccountRepository loginAccountRepo;
    private final DimEmployeeRepository employeeRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final PointService pointService;
    private final FactCustomerActivityRepository activityRepository;
    private final StringIdGeneratorService idGenerator;
    private final DormancyService dormancyService;

    @Transactional
    public void signup(SignupRequest req) {
        // 활성 계정과만 중복 체크 (탈퇴 계정과 동일 이메일은 재가입 허용)
        if (loginAccountRepo.existsByEmailAndStatus(req.getEmail(), "활성")) {
            throw BusinessRuleException.badRequest("이미 사용 중인 이메일입니다.");
        }

        String customerId = idGenerator.prefixedUuid("CUST");

        DimCustomer customer = new DimCustomer();
        customer.setCustomerId(customerId);
        customer.setName(req.getName());
        customer.setGender(req.getGender());
        customer.setBirthDate(parseBirthDate(req.getBirthDate()));
        customer.setZipcode(req.getZipcode());
        customer.setAddress(req.getAddress());
        customer.setGrade("BRONZE");
        customer.setJoinDate(LocalDate.now());
        customer.setCreatedAt(LocalDateTime.now());
        customer.setUpdatedAt(LocalDateTime.now());
        customerRepo.save(customer);

        SysLoginAccount account = new SysLoginAccount();
        account.setAccountId(idGenerator.prefixedUuid("ACC"));
        account.setAccountType("고객");
        account.setRefId(customerId);
        account.setEmail(req.getEmail());
        account.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        account.setStatus("활성");
        account.setCreatedAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());
        loginAccountRepo.save(account);
    }

    private static LocalDate parseBirthDate(String birthDate) {
        LocalDate date;
        try {
            date = LocalDate.parse(birthDate);
        } catch (DateTimeParseException e) {
            throw BusinessRuleException.badRequest("생년월일 형식이 올바르지 않습니다.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw BusinessRuleException.badRequest("생년월일은 오늘 이후일 수 없습니다.");
        }
        return date;
    }

    @Transactional
    public LoginResponse login(LoginRequest req) {
        // 휴면 고객 계정도 찾는다. 비밀번호가 맞은 뒤에만 휴면 여부를 알린다.
        SysLoginAccount account = loginAccountRepo.findByEmailAndStatus(req.getEmail(), "활성")
                .or(() -> loginAccountRepo.findByEmailAndAccountTypeAndStatus(req.getEmail(), "고객", "휴면"))
                .orElseThrow(() -> BusinessRuleException.badRequest("이메일 또는 비밀번호가 올바르지 않습니다."));

        if (!passwordEncoder.matches(req.getPassword(), account.getPasswordHash())) {
            throw BusinessRuleException.badRequest("이메일 또는 비밀번호가 올바르지 않습니다.");
        }

        if ("휴면".equals(account.getStatus())) {
            if (!Boolean.TRUE.equals(req.getReactivate())) {
                throw new DormantAccountException("휴면 계정입니다. 활성화하시겠습니까?");
            }
            dormancyService.reactivateCustomer(account);
        }

        account.setLastLoginAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());
        loginAccountRepo.save(account);

        // 고객 로그인 활동 기록
        String refId = account.getRefId();
        if ("고객".equals(account.getAccountType()) && refId != null) {
            FactCustomerActivity activity = new FactCustomerActivity();
            activity.setCustomerId(refId);
            activity.setActivityType("로그인");
            activity.setActivityDate(LocalDateTime.now());
            activity.setCreatedAt(LocalDateTime.now());
            activity.setUpdatedAt(LocalDateTime.now());
            activityRepository.save(activity);
        }

        DimCustomer customer = customerRepo.findById(account.getRefId()).orElse(null);
        if (customer != null && "고객".equals(account.getAccountType())) {
            customer.setLastVisitDt(LocalDateTime.now());  // 휴면 판정 기준
            customerRepo.save(customer);
        }
        String token = jwtUtil.generateToken(account.getAccountId(), account.getEmail(), account.getAccountType());

        return LoginResponse.builder()
                .token(token)
                .customerId(account.getRefId())
                .email(account.getEmail())
                .name(customer != null ? customer.getName() : "")
                .grade(customer != null ? customer.getGrade() : "BRONZE")
                .point(customer != null ? pointService.getBalance(customer.getCustomerId()) : 0)
                .build();
    }

    @Transactional(readOnly = true)
    public MeResponse me(String token) {
        if (!jwtUtil.validateToken(token)) {
            throw BusinessRuleException.unauthorized("유효하지 않은 토큰입니다.");
        }

        String accountId = jwtUtil.getAccountIdFromToken(token);
        SysLoginAccount account = loginAccountRepo.findById(accountId)
                .orElseThrow(() -> BusinessRuleException.notFound("계정을 찾을 수 없습니다."));

        DimCustomer customer = customerRepo.findById(account.getRefId())
                .orElseThrow(() -> BusinessRuleException.notFound("고객 정보를 찾을 수 없습니다."));

        return MeResponse.builder()
                .customerId(customer.getCustomerId())
                .email(account.getEmail())
                .name(customer.getName())
                .gender(customer.getGender() != null ? customer.getGender() : "")
                .birthDate(customer.getBirthDate())
                .zipcode(customer.getZipcode() != null ? customer.getZipcode() : "")
                .address(customer.getAddress() != null ? customer.getAddress() : "")
                .grade(customer.getGrade() != null ? customer.getGrade() : "BRONZE")
                .dormancyYn(customer.getDormancyYn() != null ? customer.getDormancyYn() : "N")
                .point(pointService.getBalance(customer.getCustomerId()))
                .build();
    }

    @Transactional
    public AdminLoginResponse adminLogin(LoginRequest req) {
        SysLoginAccount account = loginAccountRepo.findByEmailAndAccountType(req.getEmail(), "직원")
                .orElseThrow(() -> BusinessRuleException.badRequest("이메일 또는 비밀번호가 올바르지 않습니다."));

        // 비밀번호를 먼저 확인해 틀린 경우 계정 상태를 알리지 않는다.
        if (!passwordEncoder.matches(req.getPassword(), account.getPasswordHash())) {
            throw BusinessRuleException.badRequest("이메일 또는 비밀번호가 올바르지 않습니다.");
        }

        if ("휴면".equals(account.getStatus())) {
            // 직원 휴면은 reactivate 와 무관하게 슈퍼관리자만 해제한다.
            throw BusinessRuleException.forbidden("휴면 계정입니다. 관리자에게 문의하세요.");
        }
        if (!"활성".equals(account.getStatus())) {
            throw BusinessRuleException.badRequest("비활성화된 직원 계정입니다. 관리자에게 문의해주세요.");
        }

        account.setLastLoginAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());
        loginAccountRepo.save(account);

        DimEmployee employee = employeeRepo.findById(account.getRefId()).orElse(null);
        String token = jwtUtil.generateToken(account.getAccountId(), account.getEmail(), account.getAccountType());

        return AdminLoginResponse.builder()
                .token(token)
                .employeeId(account.getRefId())
                .email(account.getEmail())
                .name(employee != null ? employee.getName() : "")
                .role(account.getRole() != null ? account.getRole() : "STAFF")
                .build();
    }

    @Transactional
    public void updateProfile(String customerId, UpdateProfileRequest req) {
        DimCustomer customer = customerRepo.findById(customerId)
                .orElseThrow(() -> BusinessRuleException.notFound("고객 정보를 찾을 수 없습니다."));
        if (req.getName() != null && !req.getName().isBlank()) customer.setName(req.getName());
        if (req.getZipcode() != null) customer.setZipcode(req.getZipcode());
        if (req.getAddress() != null) customer.setAddress(req.getAddress());
        customer.setUpdatedAt(LocalDateTime.now());
        customerRepo.save(customer);
    }

    @Transactional
    public void updatePassword(String customerId, UpdatePasswordRequest req) {
        SysLoginAccount account = loginAccountRepo.findByRefId(customerId)
                .orElseThrow(() -> BusinessRuleException.notFound("계정을 찾을 수 없습니다."));
        if (!passwordEncoder.matches(req.getCurrentPassword(), account.getPasswordHash())) {
            throw BusinessRuleException.badRequest("현재 비밀번호가 올바르지 않습니다.");
        }
        account.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
        account.setUpdatedAt(LocalDateTime.now());
        loginAccountRepo.save(account);
    }

    @Transactional
    public void withdraw(String customerId) {
        SysLoginAccount account = loginAccountRepo.findByRefId(customerId)
                .orElseThrow(() -> BusinessRuleException.notFound("계정을 찾을 수 없습니다."));
        account.setStatus("탈퇴");
        account.setUpdatedAt(LocalDateTime.now());
        loginAccountRepo.save(account);
    }
}
