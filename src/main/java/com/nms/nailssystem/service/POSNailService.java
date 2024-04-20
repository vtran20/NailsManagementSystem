package com.nms.nailssystem.service;

import com.nms.nailssystem.domain.NailCustomer;
import com.nms.nailssystem.domain.NailStore;
import com.nms.nailssystem.domain.Site;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface POSNailService {
    public Site findSite (HttpServletRequest request) throws Exception;
    public NailStore findNailsStore (Site site) throws Exception;

    public Map initialData(HttpServletRequest request, Long storeId, String startDate, String endDate);

    public Map reloadData(HttpServletRequest request, Long storeId, String startDate, String endDate);

    public List<NailCustomer> searchCustomers(HttpServletRequest request, String phone, String email);

    public Map<String, Object> checkInAppointmentCustomer(Map inputData, Long storeId, LocalDateTime currentDate);

    Map<String, Object> addNailCustomerService(Map inputData, Long storeId, LocalDateTime date);

    Map<String, Object> makeAppointment(Map inputData, Long storeId);

    Map submitCustomerPayment(Long customerId, Long storeId, Map inputData, LocalDateTime date);
}
