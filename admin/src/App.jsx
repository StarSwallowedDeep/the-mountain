import { Routes, Route, useLocation } from "react-router-dom";
import { useEffect } from "react";
import AdminLayout from "./layouts/AdminLayout";
import Login from "./pages/Login";
import Dashboard from "./pages/Dashboard";
import DataTable from "./pages/DataTable";
import Employees from "./pages/Employees";
import EmployeeDetail from "./pages/EmployeeDetail";
import EmploymentHistory from "./pages/EmploymentHistory";
import HrMaster from "./pages/HrMaster";
import Attendance from "./pages/Attendance";
import ProfitLoss from "./pages/ProfitLoss";
import ProductCatalog from "./pages/ProductCatalog";
import ProductDetail from "./pages/ProductDetail";
import ProductMaster from "./pages/ProductMaster";
import InventoryMaster from "./pages/InventoryMaster";
import SalesMaster from "./pages/SalesMaster";
import ReturnsMaster from "./pages/ReturnsMaster";
import ExchangesMaster from "./pages/ExchangesMaster";
import MarketingMaster from "./pages/MarketingMaster";
import CsInquiries from "./pages/CsInquiries";
import AdminReviews from "./pages/AdminReviews";
import EventsMaster from "./pages/EventsMaster";
import PromotionsMaster from "./pages/PromotionsMaster";
import PromotionDetail from "./pages/PromotionDetail";
import FinanceMaster from "./pages/FinanceMaster";
import Approvals from "./pages/Approvals";
import GroupwareSchedule from "./pages/GroupwareSchedule";
import PurchaseMaster from "./pages/PurchaseMaster";
import ProductionMaster from "./pages/ProductionMaster";
import HomepageManagement from "./pages/HomepageManagement";

function ScrollToTop() {
  const location = useLocation();
  useEffect(() => { window.scrollTo(0, 0); }, [location.pathname]);
  return null;
}

export default function App() {
  return (
    <>
      <ScrollToTop />
      <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/" element={<AdminLayout />}>
        <Route index element={<Dashboard />} />
        <Route path="hr/employees" element={<Employees />} />
        <Route path="hr/employees/:employeeId" element={<EmployeeDetail />} />
        <Route path="hr/employment-history" element={<EmploymentHistory />} />
        <Route path="hr/master/:tab" element={<HrMaster />} />
        <Route path="hr/attendance" element={<Attendance />} />
        <Route path="products/catalog" element={<ProductCatalog />} />
        <Route path="products/catalog/:masterProductId" element={<ProductDetail />} />
        <Route path="products/master/:tab" element={<ProductMaster />} />
        <Route path="purchase/master/:tab" element={<PurchaseMaster />} />
        <Route path="production/master/:tab" element={<ProductionMaster />} />
        <Route path="inventory/master/:tab" element={<InventoryMaster />} />
        <Route path="sales/master/:tab" element={<SalesMaster />} />
        <Route path="orders/returns" element={<ReturnsMaster />} />
        <Route path="orders/exchanges" element={<ExchangesMaster />} />
        <Route path="crm/cs-inquiries" element={<CsInquiries />} />
        <Route path="crm/reviews" element={<AdminReviews />} />
        <Route path="events/master/:tab" element={<EventsMaster />} />
        <Route path="events/promotions" element={<PromotionsMaster />} />
        <Route path="events/promotions/:promotionId" element={<PromotionDetail />} />
        <Route path="finance/master/:tab" element={<FinanceMaster />} />
        <Route path="finance/profit-loss" element={<ProfitLoss />} />
        <Route path="groupware/approvals" element={<Approvals />} />
        <Route path="groupware/schedule" element={<GroupwareSchedule />} />
        <Route path="marketing/master" element={<MarketingMaster />} />
        <Route path="homepage/manage" element={<HomepageManagement />} />
        <Route path=":domain/:resource" element={<DataTable />} />
      </Route>
    </Routes>
    </>
  );
}
