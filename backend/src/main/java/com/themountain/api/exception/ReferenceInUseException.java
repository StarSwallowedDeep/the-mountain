package com.themountain.api.exception;

import java.util.List;

/**
 * 삭제하려는 데이터를 다른 데이터가 참조하고 있을 때 던진다.
 * 화면은 사용 내역을 보여 주고, 사용자가 확인하면 force=true 로 다시 요청한다.
 */
public class ReferenceInUseException extends RuntimeException {
    private final transient List<Usage> usages;
    private final boolean blocked;

    public ReferenceInUseException(String message, List<Usage> usages) {
        this(message, usages, false);
    }

    /** blocked=true 이면 force 로도 지울 수 없다(이력이 있어 참조 무결성이 깨지는 항목). */
    public ReferenceInUseException(String message, List<Usage> usages, boolean blocked) {
        super(message);
        this.usages = usages;
        this.blocked = blocked;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public List<Usage> getUsages() {
        return usages;
    }

    /** 참조하는 리소스(예: fact-payment)와 건수. */
    public record Usage(String resource, long count) {
    }
}
