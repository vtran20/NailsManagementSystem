package com.nms.nailssystem.service.impl;

import com.nimbusds.jose.shaded.gson.Gson;
import com.nms.nailssystem.configuration.exception.ResourceNotFoundException;
import com.nms.nailssystem.domain.*;
import com.nms.nailssystem.domain.helper.ServiceStatus;
import com.nms.nailssystem.repository.*;
import com.nms.nailssystem.service.POSNailService;
import com.nms.nailssystem.utils.Messages;
import com.nms.nailssystem.utils.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;



@Service
@Transactional
public class POSNailServiceImpl implements POSNailService {

    private static final int DEFAULT_SERVICE_DURATION = 60; //60 minutes
    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    SiteRepository siteRepository;

    @Autowired
    NailStoreRepository nailStoreRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    private NailEmployeeRepository nailEmployeeRepository;
    @Autowired
    private NailServiceRepository nailServiceRepository;
    @Autowired
    private NailCustomerPaymentRepository nailCustomerPaymentRepository;
    @Autowired
    private NailCustomerServiceRepository nailCustomerServiceRepository;
    @Autowired
    private NailCustomerRepository nailCustomerRepository;
    @Autowired
    private NailCustomerAppointmentRepository nailCustomerAppointmentRepository;
    @Autowired
    private NailEmployeeServiceRepository nailEmployeeServiceRepository;

    @Override
    public Site findSite(HttpServletRequest request) {
        String domain = request.getServerName();
        Optional<Site> site = siteRepository.findByDomain(domain);
        if (site.isEmpty()) {
             site = siteRepository.findBySubDomain(domain);
        }
        if (site.isPresent()) {
            return site.get();
        } else {
            throw new ResourceNotFoundException("Not Found", "Site " + domain + " not found", null, null);
        }
    }

    @Override
    public NailStore findNailsStore(Site site) {
        List<NailStore> stores = nailStoreRepository.findBySiteId(site.getId());
        if (stores != null && !stores.isEmpty()) {
            return stores.get(0);
        } else {
            throw new ResourceNotFoundException("Not Found", "Store with siteId " + site.getId() + " not found", null, null);
        }
    }

    @Override
    public Map initialData(HttpServletRequest request, Long storeId, String startDate, String endDate) {
        Map dataObject = new HashMap();
        Site site = findSite(request);
        if (storeId <= 0) {
            NailStore nailStore = findNailsStore(site);
            storeId = nailStore != null? nailStore.getId() : 0;
        }

        List <NailStore> stores = nailStoreRepository.findBySiteId(site.getId());
        LocalDateTime startTime = LocalDateTime.parse(startDate, WebUtil.DEFAULT_LOCAL_DATETIME_FORMAT);
        LocalDateTime endTime = LocalDateTime.parse(endDate, WebUtil.DEFAULT_LOCAL_DATETIME_FORMAT);

        if (storeId > 0) {
            dataObject.put("stores",stores);
            dataObject.put("employees", nailEmployeeRepository.findByStoreId(storeId));
            List<NailService> serviceGroups = nailServiceRepository.findByGroupIsNullAndStoreId(storeId);
            List<NailService> services = new ArrayList<NailService>();
            if (serviceGroups != null) {
                for (NailService group : serviceGroups) {
                    List<NailService> children = nailServiceRepository.findByGroupId(group.getId());
                    services.addAll(children);
                }
            }

            dataObject.put("serviceGroups",serviceGroups);
            dataObject.put("services",services);
            dataObject.put("payments",nailCustomerPaymentRepository.findByStartDateAndEndDateAndStoreId(startTime, endTime, storeId));

            List<NailCustomerService> nailCustomerServices = nailCustomerServiceRepository.findByCustomerServicesByDate(startTime, endTime, storeId);
            dataObject.put("customerServices",nailCustomerServices);
            List<NailCustomer> customers = new ArrayList<NailCustomer>();
            for (NailCustomerService customerService : nailCustomerServices) {
                NailCustomer customer = customerService.getNailCustomer();
                if (customer != null) {
                    //set customer id to customer service.
                    customerService.setCustomerId(customer.getId());
                    customers.add(customer);
                }

                /*
                 * ERROR [org.hibernate.LazyInitializationException] - <failed to lazily initialize a collection of role: com.easysoft.ecommerce.model.NailService.nailCustomerServices, no session or session was closed>
                 * Root cause:
                 *  customerService.getNailService() set lazy load, so cannot call something like NailService service = customerService.getNailService();
                 */

                Optional<NailService> service = nailServiceRepository.findById(customerService.getServiceId());
                //set customer id to customer service.
                service.ifPresent(nailService -> customerService.setServiceId(nailService.getId()));
            }
            List<NailCustomer> checkedInCustomers = nailCustomerRepository.findByCheckedInCustomersByDate(startTime, endTime, storeId);
            for (NailCustomer c : checkedInCustomers) {
                if (!customers.contains(c)) {
                    customers.add(c);
                }
            }
            List<NailCustomerAppointment> nailCustomerAppointments = nailCustomerAppointmentRepository.findByCustomerAppointmentsByDate(startTime, endTime, storeId);
            for (NailCustomerAppointment appointment : nailCustomerAppointments) {
                if (!customers.contains(appointment.getNailCustomer())) {
                    customers.add(appointment.getNailCustomer());
                }
            }
            dataObject.put("appointments", nailCustomerAppointments);

            dataObject.put("customers", customers);

            List<NailEmployeeService> nailEmployeeServices = nailEmployeeServiceRepository.findByEmployeeServicesByDate(startTime, endTime, storeId);
            dataObject.put("employeeServices", nailEmployeeServices);
            for (NailEmployeeService employeeService : nailEmployeeServices) {
                //adding customerService id to customers
                NailEmployee employee = employeeService.getNailEmployee();
                if (employee != null) {
                    employeeService.setEmployeeId(employee.getId());
                }
                NailCustomerService customerService = employeeService.getNailCustomerService();
                if (customerService != null) {
                    employeeService.setCustomerServiceId(customerService.getId());
                }
            }
        } else {
            dataObject.put("stores",stores);
        }
        return dataObject;
    }

    @Override
    public Map reloadData(HttpServletRequest request, Long storeId, String startDate, String endDate) {
        Map dataObject = new HashMap();
        Site site = findSite(request);
        if (storeId <= 0) {
            NailStore nailStore = findNailsStore(site);
            storeId = nailStore != null? nailStore.getId() : 0;
        }
        LocalDateTime startTime = LocalDateTime.parse(request.getParameter("startDate"), WebUtil.DEFAULT_LOCAL_DATETIME_FORMAT);
        LocalDateTime endTime = LocalDateTime.parse(request.getParameter("endDate"), WebUtil.DEFAULT_LOCAL_DATETIME_FORMAT);

        if (storeId > 0) {
            dataObject.put("appointments", nailCustomerAppointmentRepository.findByCustomerAppointmentsByDate(startTime, endTime, storeId));

            List<NailCustomerService> nailCustomerServices = nailCustomerServiceRepository.findByCustomerServicesByDate(startTime, endTime, storeId);
            dataObject.put("customerServices",nailCustomerServices);
            List<NailCustomer> customers = new ArrayList<NailCustomer>();
            for (NailCustomerService customerService : nailCustomerServices) {
                NailCustomer customer = customerService.getNailCustomer();
                if (customer != null) {
                    //set customer id to customer service.
                    customerService.setCustomerId(customer.getId());
                    customers.add(customer);
                }

                Optional<NailService> service = nailServiceRepository.findById(customerService.getServiceId());
                //set customer id to customer service.
                service.ifPresent(nailService -> customerService.setServiceId(nailService.getId()));
            }

            List<NailCustomer> checkedInCustomers = nailCustomerRepository.findByCheckedInCustomersByDate(startTime, endTime, storeId);
            for (NailCustomer c : checkedInCustomers) {
                if (!customers.contains(c)) {
                    customers.add(c);
                }
            }
            dataObject.put("customers", customers);

            List<NailEmployeeService> nailEmployeeServices = nailEmployeeServiceRepository.findByEmployeeServicesByDate(startTime, endTime, storeId);
            dataObject.put("employeeServices", nailEmployeeServices);
            for (NailEmployeeService employeeService : nailEmployeeServices) {
                //adding customerService id to customers
                NailEmployee employee = employeeService.getNailEmployee();
                if (employee != null) {
                    employeeService.setEmployeeId(employee.getId());
                }
                NailCustomerService customerService = employeeService.getNailCustomerService();
                if (customerService != null) {
                    employeeService.setCustomerServiceId(customerService.getId());
                }
            }
        }
        return dataObject;
    }

    @Override
    public List<NailCustomer> searchCustomers(HttpServletRequest request, String phone, String email) {
        Site site = findSite(request);
        List <NailStore> stores = nailStoreRepository.findBySiteId(site.getId());
        NailStore nailStore = null;
        List<NailCustomer> nailCustomers = null;
        Pageable pageable = PageRequest.of(0, 5);
        if (stores != null && stores.size() > 0) {
            nailStore = stores.get(0);
            if (!ObjectUtils.isEmpty(phone)) {
                nailCustomers = nailCustomerRepository.findCustomersByPhone(phone, nailStore.getId(), pageable);
            } else if (!ObjectUtils.isEmpty(email)) {
                nailCustomers = nailCustomerRepository.findCustomersByEmail(email, nailStore.getId(), pageable);
            }

        }
        return nailCustomers;
    }

    public Optional<NailCustomer> findCustomer (Map inputData, Long storeId) {
        Long customerId = inputData.get("id") != null ? Long.parseLong(String.valueOf(inputData.get("id"))) : 0L;
        String email = inputData.get("email") != null ? (String) inputData.get("email") : "";
        String phone = inputData.get("phone") != null ? (String) inputData.get("phone") : "";
        return findCustomer(customerId, phone, email, storeId);
    }
    public Optional<NailCustomer> findCustomer (Long customerId, String phone, String email, Long storeId) {
        Optional<NailCustomer> customer = customerId > 0? nailCustomerRepository.findById(customerId) : Optional.empty();
        if (customer.isEmpty()) {
            List<NailCustomer> customers = !ObjectUtils.isEmpty(phone)? nailCustomerRepository.findCustomersByPhone(phone, storeId, PageRequest.of(0, 1)) : null;
            if (customers != null && !customers.isEmpty()) {
                customer = Optional.ofNullable(customers.get(0));
            } else {
                customers = !ObjectUtils.isEmpty(email)? nailCustomerRepository.findCustomersByEmail(email, storeId, PageRequest.of(0, 1)) : null;
                if (customers != null && !customers.isEmpty()) {
                    customer = Optional.ofNullable(customers.get(0));
                }
            }
        }
        return customer;
    }

    public Map<String, Object> checkInAppointmentCustomer(Map inputData, Long storeId, LocalDateTime currentDate) {
        Map<String, Object> result = new HashMap<String, Object>();

        List<NailCustomerService> customerServices = new ArrayList<NailCustomerService>();

        Optional<NailCustomer> customer = findCustomer(inputData, storeId);

        if (customer.isPresent()){
            if (!customer.get().getStatus().equals(ServiceStatus.SCHEDULED.toString())) {
                customer.get().setStatus(ServiceStatus.WAITING.toString());
            }
            customer.get().setCheckIn(currentDate); //this will be used when reload the POS. Customer may be removed all customer services
            List csIds = inputData.get("customerServices") != null? (List) inputData.get("customerServices") : null;
            if (csIds == null || csIds.size() == 0) {
                throw new ResourceNotFoundException("Not Found", "Cannot find your appointment", null, null);
            } else {
                for (Object obj : csIds) {
                    if (obj instanceof Integer) {
                        Long csId = Long.valueOf((Integer) obj);
                        Optional<NailCustomerService> customerService = nailCustomerServiceRepository.findById(csId);
                        if (customerService.isPresent()) {
                            nailCustomerServiceRepository.saveAndFlush(customerService.get());
                            customerServices.add(customerService.get());
                        }
                    }
                }
            }
            result.put("customer", customer);
            result.put("customerServices", customerServices);

        } else {
            throw new ResourceNotFoundException("Not Found", "Cannot find your appointment", null, null);
        }


        return result;
    }

    @Override
    public Map<String, Object> addNailCustomerService(Map inputData, Long storeId, LocalDateTime date) {
        Map<String, Object> result = new HashMap<String, Object>();

        List<NailCustomerService> customerServices = new ArrayList<NailCustomerService>();

        String email = inputData.get("email") != null ? (String) inputData.get("email") : "";
        String phone = inputData.get("phone") != null ? (String) inputData.get("phone") : "";

        Optional<NailCustomer> customer = findCustomer(0L, phone, email, storeId);

        if (customer.isEmpty()){

            customer = Optional.of(new NailCustomer());
            customer.get().setFirstName(inputData.get("firstName") != null ? (String) inputData.get("firstName") : "");
            customer.get().setLastName(inputData.get("lastName") != null ? (String) inputData.get("lastName") : "");
            customer.get().setEmail(email);
            customer.get().setPhone(phone);

            Optional<NailStore> nailStore = nailStoreRepository.findById(storeId);
            if (nailStore.isPresent()) {
                customer.get().setStore(nailStore.get());
                customer.get().setActive("Y");
                customer.get().setStatus(ServiceStatus.WAITING.toString());
                nailCustomerRepository.saveAndFlush(customer.get());

            }
        }
        //Set checkin to current date for both old and new customer.
        customer.get().setCheckIn(date);

        List serviceIds = inputData.get("services") != null? (List) inputData.get("services") : null;
        if (serviceIds != null && serviceIds.size() > 0) {
            for (Object obj : serviceIds) {
                if (obj instanceof String i) {
                    Long serviceId = Long.parseLong(i);
                    Optional<NailService> service = nailServiceRepository.findById(serviceId);
                    if (service.isPresent()) {
                        NailCustomerService customerService = new NailCustomerService();
                        customerService.setNailService(service.get());
                        customerService.setNailCustomer(customer.get());
                        customerService.setPrice(service.get().getPrice());
                        customerService.setServiceDate(date);
                        nailCustomerServiceRepository.saveAndFlush(customerService);
                        customerServices.add(customerService);
                    }
                }
            }
        }
        result.put("customer", customer);
        result.put("customerServices", customerServices);

        return result;
    }

    public Map<String, Object> makeAppointment(Map inputData, Long storeId) {
        Map<String, Object> result = new HashMap<String, Object>();
        Messages messages = new Messages();
        List<NailCustomerService> customerServices = new ArrayList<NailCustomerService>();
        List<NailEmployeeService> employeeServices = new ArrayList<NailEmployeeService>();

        String startDate = inputData.get("startDate") != null? (String) inputData.get("startDate") : null;
        LocalDateTime serviceDate = null;
        int appointmentDuration = 0;

        if (startDate != null) {
            serviceDate = LocalDateTime.parse(startDate, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            if (serviceDate.isBefore(LocalDateTime.now())) {
                messages.addError("Cannot make appointment in the past. Please select time for appointment");
                result.put("messages", messages);
                return result;
            }
        } else {
            messages.addError("Please select time for appointment");
            result.put("messages", messages);
            return result;
        }

        String email = inputData.get("email") != null ? (String) inputData.get("email") : "";
        String phone = inputData.get("phone") != null ? (String) inputData.get("phone") : "";

        Optional<NailCustomer> customer = findCustomer(inputData, storeId);

        if (customer.isEmpty()){

            customer = Optional.of(new NailCustomer());
            customer.get().setFirstName(inputData.get("firstName") != null ? (String) inputData.get("firstName") : "");
            customer.get().setLastName(inputData.get("lastName") != null ? (String) inputData.get("lastName") : "");
            customer.get().setEmail(email);
            customer.get().setPhone(phone);

            Optional<NailStore> nailStore = nailStoreRepository.findById(storeId);
            if (nailStore.isPresent()) {
                customer.get().setStore(nailStore.get());
                customer.get().setActive("Y");
                customer.get().setStatus(ServiceStatus.SCHEDULED.toString());
                nailCustomerRepository.saveAndFlush(customer.get());

            }
        } else {
            customer.get().setStatus(ServiceStatus.SCHEDULED.toString());
            nailCustomerRepository.saveAndFlush(customer.get());
        }

        List serviceIds = inputData.get("services") != null? (List) inputData.get("services") : null;
        List <NailService> services = new ArrayList<NailService>();
        if (serviceIds != null && serviceIds.size() > 0) {
            for (Object obj : serviceIds) {
                if (obj instanceof String i) {
                    Long serviceId = Long.parseLong(i);
                    Optional<NailService> service = nailServiceRepository.findById(serviceId);
                    if (service.isPresent()) {
                        services.add(service.get());
                        //calculate duration
                        if (service.get().getMinutes() <= 0) {
                            appointmentDuration += DEFAULT_SERVICE_DURATION; // assume this server will take 60 minutes.
                        } else {
                            appointmentDuration += service.get().getMinutes();
                        }

                    }
                }
            }
        } else {
            messages.addError("Please select services");
            result.put("messages", messages);
            return result;
        }

        //Add Appointment
        Long employeeId = inputData.get("employeeId") != null? Long.parseLong(String.valueOf(inputData.get("employeeId"))) : 0;
        Optional<NailEmployee> employee = nailEmployeeRepository.findById(employeeId);
        NailCustomerAppointment customerAppointment = new NailCustomerAppointment();
        customerAppointment.setStartTime(serviceDate);
        customerAppointment.setEndTime(serviceDate.plusMinutes(appointmentDuration));
        if (inputData.get("note") != null) {
            customerAppointment.setCustomerNote(String.valueOf(inputData.get("note")));
        }
        customerAppointment.setNailCustomer(customer.get());
        customerAppointment.setNailEmployee(employee.get());
        Optional<NailStore> store = nailStoreRepository.findById(storeId);
        store.ifPresent(customerAppointment::setStore);
        nailCustomerAppointmentRepository.saveAndFlush(customerAppointment);


        for (NailService service: services) {
            //Add customer services
            NailCustomerService customerService = new NailCustomerService();
            customerService.setNailService(service);
            customerService.setNailCustomer(customer.get());
            if (service != null) {
                customerService.setPrice(service.getPrice());
            }
            customerService.setServiceDate(serviceDate);
            customerService.setAppointment(customerAppointment);
            nailCustomerServiceRepository.saveAndFlush(customerService);
            customerServices.add(customerService);

            //Add employee services
            NailEmployeeService employeeService = new NailEmployeeService();
            employeeService.setNailEmployee(employee.get());
            employeeService.setNailCustomerService(customerService);
            employeeService.setServicePrice(customerService.getPrice());
            nailEmployeeServiceRepository.saveAndFlush(employeeService);
            employeeServices.add(employeeService);

        }
        if (customerAppointment.getStartTime().toLocalDate().equals(LocalDateTime.now().toLocalDate())) { //today
            result.put("customer", customer);
            result.put("customerServices", customerServices);
            result.put("employeeServices", employeeServices);
            result.put("appointment", customerAppointment);
        } else {
            result.put("appointment", customerAppointment);
        }

        return result;
    }

    @Override
    public Map submitCustomerPayment(Long customerId, Long storeId, Map inputData, LocalDateTime date) {
        Map  result = new HashMap();
        Messages messages = new Messages();
        Map currentCheckout = (Map) inputData.get("currentCheckout");
        //Validate data
        List <Integer> employeeIds = (List<Integer>) inputData.get("employeeIds");
        //Many employees work on the same customer
        //Update employeeService
        List <Map> employeeServices = (List<Map>) inputData.get("employeeServices");
        if (employeeIds != null && employeeIds.size() > 1) {
            //Validate to make sure tip enter correctly.
            Integer totalTip = getTotalTips(employeeServices);
            Integer globalTipPrice = currentCheckout.get("tipPrice") != null ? (Integer) currentCheckout.get("tipPrice") : 0;
            if (!totalTip.equals(globalTipPrice)) {
                messages.addError("Tips of the employees don't match with total tip.");
                result.put("messages", messages);
                return result;
            }
        }

        //Insert Payment
        Optional<NailCustomer> customer = nailCustomerRepository.findById(customerId);
        Optional<NailStore> store = nailStoreRepository.findById(storeId);
        NailCustomerPayment payment = new NailCustomerPayment();
        payment.setServicePrice(currentCheckout.get("servicePrice") != null? Long.parseLong(String.valueOf(currentCheckout.get("servicePrice") )): 0);
        payment.setTaxPrice(currentCheckout.get("taxPrice") != null ? Long.parseLong(String.valueOf(currentCheckout.get("taxPrice") )) : 0);
        payment.setTipPrice(currentCheckout.get("tipPrice") != null ? Long.parseLong(String.valueOf(currentCheckout.get("tipPrice") )) : 0);
        payment.setTotalPrice(currentCheckout.get("totalPrice") != null ? Long.parseLong(String.valueOf(currentCheckout.get("totalPrice") )) : 0);
        payment.setCredit(String.valueOf(currentCheckout.get("credit")));
        payment.setCash(String.valueOf(currentCheckout.get("cash")));
        payment.setCheck(String.valueOf(currentCheckout.get("check")));
        payment.setGiftcard(String.valueOf(currentCheckout.get("giftcard")));
        customer.ifPresent(payment::setNailCustomer);
        store.ifPresent(payment::setStore);

        Gson gson = new Gson();
        String json = gson.toJson(inputData);
        payment.setServiceSession(json);
        payment.setCreatedDate(date);
        nailCustomerPaymentRepository.saveAndFlush(payment);

        customer.get().setStatus(ServiceStatus.COMPLETED.toString());
        nailCustomerRepository.saveAndFlush(customer.get());

        if (employeeIds != null && employeeIds.size() > 1) {
            for (Map map : employeeServices) {
                Long employeeServiceId = Long.parseLong(String.valueOf(map.get("id")));
                Optional<NailEmployeeService> employeeService = nailEmployeeServiceRepository.findById(employeeServiceId);
                if (employeeService.isPresent()) {
                    employeeService.get().setServicePrice(map.get("servicePrice") != null ? Long.parseLong(String.valueOf(map.get("servicePrice") )) : 0);
                    employeeService.get().setTipPrice(map.get("tipPrice") != null ? Long.parseLong(String.valueOf(map.get("tipPrice") )) : 0);
                    employeeService.get().setNailCustomerPayment(payment);
                    nailEmployeeServiceRepository.saveAndFlush(employeeService.get());
                }
            }
        } else {
            boolean chargeTip = false;
            for (Map map : employeeServices) {
                Long employeeServiceId = Long.parseLong(String.valueOf(map.get("id") ));
                Optional<NailEmployeeService> employeeService = nailEmployeeServiceRepository.findById(employeeServiceId);
                if (employeeService.isPresent()) {
                    employeeService.get().setServicePrice(map.get("servicePrice") != null ? Long.parseLong(String.valueOf(map.get("servicePrice") )) : 0);
                    if (!chargeTip) {
                        employeeService.get().setTipPrice(currentCheckout.get("tipPrice") != null ? Long.parseLong(String.valueOf(map.get("tipPrice") )) : 0);
                        chargeTip = true;
                    }
                    employeeService.get().setNailCustomerPayment(payment);
                    nailEmployeeServiceRepository.saveAndFlush(employeeService.get());
                }
            }

        }

        result.put("payment", payment);
        result.put("customer", customer);

        return result;
    }

    private Integer getTotalTips (List <Map>employeeServices) {
        Integer totalTip = 0;
        for (Map map : employeeServices) {
            totalTip += map.get("tipPrice") != null ? (Integer)map.get("tipPrice") : 0;
        }
        return totalTip;
    }
}
