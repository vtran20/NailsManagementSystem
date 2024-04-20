package com.nms.nailssystem.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nms.nailssystem.configuration.exception.ResourceNotFoundException;
import com.nms.nailssystem.domain.*;
import com.nms.nailssystem.domain.helper.ServiceStatus;
import com.nms.nailssystem.repository.*;
import com.nms.nailssystem.service.POSNailService;
import com.nms.nailssystem.utils.Messages;
import com.nms.nailssystem.utils.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


/**
 * 400 Bad Request – This means that client-side input fails validation.
 * 401 Unauthorized – This means the user isn't authorized to access a resource. It usually returns when the user isn’t authenticated.
 * 403 Forbidden – This means the user is authenticated, but it’s not allowed to access a resource.
 * 404 Not Found – This indicates that a resource is not found.
 * 500 Internal server error – This is a generic server error. It probably shouldn't be thrown explicitly.
 * 502 Bad Gateway – This indicates an invalid response from an upstream server.
 * 503 Service Unavailable – This indicates that something unexpected happened on server side (It can be anything like server overload, some parts of the system failed, etc.).
 * <p>
 * {
 * "status" : 400,
 * "message" : "File not found",
 * "code" : 2912,
 * "more_info" : "https://abc.com/info",
 * }
 */


@RestController
@RequestMapping("/api/v1")
public class POSAPIsController {
    private Logger log = LoggerFactory.getLogger(POSAPIsController.class);

    @Autowired
    UserRepository userRepository;

    @Autowired
    SiteRepository siteRepository;

    @Autowired
    POSNailService posNailService;

    @Autowired
    AuthenticationManager authenticationManager;
    @Autowired
    private NailCustomerRepository nailCustomerRepository;
    @Autowired
    private NailStoreRepository nailStoreRepository;
    @Autowired
    private NailEmployeeRepository nailEmployeeRepository;
    @Autowired
    private NailServiceRepository nailServiceRepository;
    @Autowired
    private NailCustomerServiceRepository nailCustomerServiceRepository;
    @Autowired
    private NailEmployeeServiceRepository nailEmployeeServiceRepository;
    @Autowired
    private NailCustomerAppointmentRepository nailCustomerAppointmentRepository;
    @Autowired
    private ErrorLogRepository errorLogRepository;

    @GetMapping("/users/{userId}")
    public User getUser(@PathVariable Long userId, Authentication authentication) {
        return userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Not Found", "UserId " + userId + " not found", null, null));
    }

    @GetMapping("/users")
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @PutMapping("/users/{userId}")
    public User updateUser(@PathVariable Long userId, @RequestBody User userRequest) {
        return userRepository.findById(userId).map(user -> {
            if (user.getFirstName() != null && !user.getFirstName().equals(userRequest.getFirstName())) {
                user.setFirstName(userRequest.getFirstName());
            }
            if (user.getLastName() != null && !user.getLastName().equals(userRequest.getLastName())) {
                user.setLastName(userRequest.getLastName());
            }
            if (user.getUsername() != null && !user.getUsername().equals(userRequest.getUsername())) {
                user.setUsername(userRequest.getUsername());
            }
            return userRepository.save(user);
        }).orElseThrow(() -> new ResourceNotFoundException("Not Found", "UserId " + userId + " not found", null, null));
    }

    @GetMapping("/users/username/{username}")
    public User getUser(@PathVariable String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("Not Found", "Username " + username + " not found", null, null));
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable Long userId) {
        return userRepository.findById(userId).map(user -> {
            userRepository.delete(user);
            return ResponseEntity.ok().build();
        }).orElseThrow(() -> new ResourceNotFoundException("Not Found", "UserId " + userId + " not found", null, null));
    }


    @GetMapping("/initialData")
    public Map initialNailsData(HttpServletRequest request,
                         @RequestParam(required = false, value = "") final Long storeId,
                         @RequestParam(required = false, value = "") final String startDate,
                         @RequestParam(required = false, value = "") final String endDate
    ) throws Exception {

        return posNailService.initialData (request, storeId, startDate, endDate);
    }

    @GetMapping("/reload")
    public Map reload(HttpServletRequest request,
               @RequestParam(required = false, value = "") final Long storeId,
               @RequestParam(required = false, value = "") final String startDate,
               @RequestParam(required = false, value = "") final String endDate
    ) throws Exception {
        return posNailService.reloadData (request, storeId, startDate, endDate);
    }

    @GetMapping("/searchNailCustomer")
    public List<NailCustomer> searchCustomers(HttpServletRequest request, @RequestParam(required = false, value = "") final String phone, @RequestParam(required = false, value = "") final String email) throws Exception {
        return posNailService.searchCustomers (request, phone, email);
    }

    /************************Customers**********************/
    //-------------------Retrieve All Customers--------------------------------------------------------

    @GetMapping("/customers/")
    public ResponseEntity listAllNailCustomers(@RequestParam(required = false, value = "") final Long storeId) {
        List<NailCustomer> customers = nailCustomerRepository.findByStoreId(storeId);
        return new ResponseEntity(customers, HttpStatus.OK);
    }


    //-------------------Retrieve Single NailCustomer--------------------------------------------------------

    @GetMapping("/customers/{id}")
    public ResponseEntity getNailCustomer(@PathVariable("id") long id) {
        Optional<NailCustomer> customer = nailCustomerRepository.findById(id);
        if (customer.isPresent()) {
            return new ResponseEntity(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity(customer, HttpStatus.OK);
    }



    //-------------------Create a NailCustomer--------------------------------------------------------
    @PostMapping("/customers/")
    public ResponseEntity createNailCustomer(@RequestBody NailCustomer customer, @RequestParam(required = false, value = "") final Long storeId) {
        List<NailCustomer> existing = nailCustomerRepository.findCustomersByPhone(customer.getPhone(), storeId, PageRequest.of(0, 1));
        if (existing != null && !existing.isEmpty()){
            customer = existing.get(0);
        } else {
            Optional<NailStore> nailStore = nailStoreRepository.findById(storeId);
            if (nailStore.isPresent()) {
                customer.setStore(nailStore.get());
                customer.setActive("Y");
                nailCustomerRepository.saveAndFlush(customer);
            } else {
                throw new ResourceNotFoundException("Not Found", "Store Id " + storeId + " not found", null, null);
            }
        }
        return new ResponseEntity(customer, HttpStatus.CREATED);
    }


    //------------------- Update a NailCustomer --------------------------------------------------------

    @PutMapping("/customers/{id}")
    public ResponseEntity updateNailCustomer(@PathVariable("id") long id, @RequestBody NailCustomer customer, @RequestParam(required = false, value = "") final Long storeId) {
        Optional<NailCustomer> currentNailCustomer =nailCustomerRepository.findById(id);

        if (currentNailCustomer.isEmpty()) {
            return new ResponseEntity(HttpStatus.NOT_FOUND);
        }

        if (customer.getFirstName() != null && !customer.getFirstName().equals(currentNailCustomer.get().getFirstName())) {
            currentNailCustomer.get().setFirstName(customer.getFirstName());
        }
        if (customer.getLastName() != null && !customer.getLastName().equals(currentNailCustomer.get().getLastName())) {
            currentNailCustomer.get().setLastName(customer.getLastName());
        }
        if (customer.getPhone() != null && !customer.getPhone().equals(currentNailCustomer.get().getPhone())) {
            currentNailCustomer.get().setPhone(customer.getPhone());
        }
        if (customer.getEmail() != null && !customer.getEmail().equals(currentNailCustomer.get().getEmail())) {
            currentNailCustomer.get().setEmail(customer.getEmail());
        }
        if (customer.getActive() != null && !customer.getActive().equals(currentNailCustomer.get().getActive())) {
            currentNailCustomer.get().setActive(customer.getActive());
        }
        if (customer.getStatus() != null && !customer.getStatus().equals(currentNailCustomer.get().getStatus())) {
            currentNailCustomer.get().setStatus(customer.getStatus());
        }

        nailCustomerRepository.saveAndFlush(currentNailCustomer.get());
        return new ResponseEntity<>(currentNailCustomer.get(), HttpStatus.OK);
    }

    @PutMapping("/customers/{id}/checkIn")
    public ResponseEntity<NailCustomer> checkInCustomer(HttpServletRequest request, @PathVariable("id") Long id,
                                                        @RequestParam(required = false, value = "") final Long storeId,
                                                        @RequestParam(required = false, value = "") final String currentDate) {
        LocalDateTime date = LocalDateTime.parse(currentDate, WebUtil.DEFAULT_LOCAL_DATETIME_FORMAT);
        Optional<NailCustomer> currentNailCustomer = nailCustomerRepository.findById(id);
        if (currentNailCustomer.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        currentNailCustomer.get().setCheckIn(date);
        currentNailCustomer.get().setStatus(ServiceStatus.WAITING.toString());
        nailCustomerRepository.saveAndFlush(currentNailCustomer.get());
        return new ResponseEntity<>(currentNailCustomer.get(), HttpStatus.OK);
    }

    //------------------- Delete a NailCustomer --------------------------------------------------------

    @DeleteMapping("/customers/{id}")
    public ResponseEntity<NailCustomer> deleteNailCustomer(@PathVariable("id") long id, @RequestParam(required = false, value = "") final Long storeId) {
        nailCustomerRepository.deleteById(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }


    /************************Employees**********************/
    //-------------------Retrieve All Employees--------------------------------------------------------

    @GetMapping("/employees/")
    public ResponseEntity<List<NailEmployee>> listAllNailEmployees(@RequestParam(required = false, value = "") final Long storeId) {
        List<NailEmployee> employees = nailEmployeeRepository.findByStoreId(storeId);
        if(employees.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);//You many decide to return HttpStatus.NOT_FOUND
        }
        return new ResponseEntity<>(employees, HttpStatus.OK);
    }


    //-------------------Retrieve Single NailEmployee--------------------------------------------------------

    @GetMapping("/employees/{id}")
    public ResponseEntity<NailEmployee> getNailEmployee(@PathVariable("id") long id, @RequestParam(required = false, value = "") final Long storeId) {
        Optional<NailEmployee> employee = nailEmployeeRepository.findById(id);
        if (employee.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(employee.get(), HttpStatus.OK);
    }



    //-------------------Create a NailEmployee--------------------------------------------------------

    @PostMapping("/employees/")
    public ResponseEntity createNailEmployee(@RequestBody NailEmployee employee, @RequestParam(required = false, value = "") final Long storeId) {
        Map result = new HashMap();
        Messages messages = new Messages();
        if (employee.isEmptyId()) {
            Optional<NailStore> nailStore = nailStoreRepository.findById(storeId);
            if (nailStore.isPresent()) {
                employee.setStore(nailStore.get());
                employee.setActive("Y");
                nailEmployeeRepository.saveAndFlush(employee);
                messages.addInfo("The employee has been created.");
                result.put("messages", messages);
                result.put("employee", employee);
                return new ResponseEntity(result, HttpStatus.CREATED);
            } else {
                throw new ResourceNotFoundException("Not Found", "Store Id " + storeId + " not found", null, null);
            }
        } else {
            messages.addError("Cannot create a new Employee.");
            result.put("messages", messages);
            return new ResponseEntity(result, HttpStatus.OK);
        }
    }

    //------------------- Update a NailEmployee --------------------------------------------------------
    @PutMapping("/employees/{id}")
    public ResponseEntity updateNailEmployee(@PathVariable("id") long id, @RequestBody NailEmployee employee, @RequestParam(required = false, value = "") final Long storeId) {
        Map result = new HashMap();
        Messages messages = new Messages();
        if (!employee.isEmptyId()) {
            Optional<NailEmployee> nailEmployee = nailEmployeeRepository.findById(employee.getId());
            boolean isUpdate = false;
            if (nailEmployee.isPresent()) {
                if (employee.getFirstName() != null && !employee.getFirstName().equals(nailEmployee.get().getFirstName())) {
                    nailEmployee.get().setFirstName(employee.getFirstName());
                    isUpdate = true;
                }
                if (employee.getLastName() != null && !employee.getLastName().equals(nailEmployee.get().getLastName())) {
                    nailEmployee.get().setLastName(employee.getLastName());
                    isUpdate = true;
                }
                if (employee.getPhone() != null && !employee.getPhone().equals(nailEmployee.get().getPhone())) {
                    nailEmployee.get().setPhone(employee.getPhone());
                    isUpdate = true;
                }
                if (employee.getEmail() != null && !employee.getEmail().equals(nailEmployee.get().getEmail())) {
                    nailEmployee.get().setEmail(employee.getEmail());
                    isUpdate = true;
                }
                if (isUpdate) {
                    nailEmployeeRepository.saveAndFlush(nailEmployee.get());
                    messages.addInfo("The employee has been updated.");
                    result.put("employee", nailEmployee);
                } else {
                    messages.addInfo("Nothing change.");
                }
            } else {
                messages.addError("Cannot find this employee data. It may have been deleted.");
            }
        } else {
            messages.addError("Cannot find this employee data. It may have been deleted.");
        }
        result.put("messages", messages);
        return new ResponseEntity(result, HttpStatus.OK);
    }

    //------------------- Delete a NailEmployee --------------------------------------------------------
    @DeleteMapping("/employees/{id}")
    public ResponseEntity deleteNailEmployee(@PathVariable("id") long id, @RequestParam(required = false, value = "") final Long storeId) {
        nailEmployeeRepository.deleteById(id);
        Messages messages = new Messages();
        messages.addInfo("The employee has been deleted.");
        return new ResponseEntity(messages, HttpStatus.OK);
    }

    /************************Services**********************/
    //-------------------Retrieve All Services--------------------------------------------------------

    @GetMapping("/services/")
    public ResponseEntity<List<NailService>> listAllNailServices(@RequestParam(required = false, value = "") final Long storeId) {
        List<NailService> services = nailServiceRepository.findByStoreId(storeId);
        if(services.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);//You many decide to return HttpStatus.NOT_FOUND
        }
        return new ResponseEntity<>(services, HttpStatus.OK);
    }


    //-------------------Retrieve Single NailService--------------------------------------------------------
    @GetMapping("/services/{id}")
    public ResponseEntity<NailService> getNailService(@PathVariable("id") long id, @RequestParam(required = false, value = "") final Long storeId) {
        Optional<NailService> service = nailServiceRepository.findById(id);
        if (service.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(service.get(), HttpStatus.OK);
    }

    //-------------------Create a NailService--------------------------------------------------------
    @PostMapping("/services/")
    public ResponseEntity createNailService(@RequestBody NailService service, UriComponentsBuilder ucBuilder, @RequestParam(required = false, value = "") final Long storeId) throws Exception {
        Map result = new HashMap();
        Messages messages = new Messages();
        if (service.isEmptyId()) {
            Optional<NailStore> nailStore = nailStoreRepository.findById(storeId);
            if (service.getGroupId() != null && service.getGroupId() > 0) {
                Optional<NailService> group = nailServiceRepository.findById(service.getGroupId());
                group.ifPresent(service::setGroup);
            }
            if (nailStore.isPresent()) {
                service.setStore(nailStore.get());
                service.setActive("Y");
                nailServiceRepository.saveAndFlush(service);
                messages.addInfo("The service has been created.");
                result.put("messages", messages);
                result.put("service", service);
                return new ResponseEntity(result, HttpStatus.CREATED);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } else {
            messages.addError("Cannot create a new Service.");
            result.put("messages", messages);
            return new ResponseEntity(result, HttpStatus.OK);
        }
    }


    //------------------- Update a NailService --------------------------------------------------------

    @PutMapping("/services/{id}")
    public ResponseEntity updateNailService(@PathVariable("id") long id, @RequestBody NailService service, @RequestParam(required = false, value = "") final Long storeId) throws Exception {
        Map result = new HashMap();
        Messages messages = new Messages();
        if (!service.isEmptyId()) {
            Optional<NailService> nailService = nailServiceRepository.findById(service.getId());
            boolean isUpdate = false;
            if (nailService.isPresent()) {
                if (service.getName() != null && !service.getName().equals(nailService.get().getName())) {
                    nailService.get().setName(service.getName());
                    isUpdate = true;
                }
                if (service.getPrice() != nailService.get().getPrice()) {
                    nailService.get().setPrice(service.getPrice());
                    isUpdate = true;
                }
                if (service.getMinutes() != nailService.get().getMinutes()) {
                    nailService.get().setMinutes(service.getMinutes());
                    isUpdate = true;
                }
                if ((nailService.get().getGroupId() != null && !nailService.get().getGroupId().equals(service.getGroupId())) ||
                        service.getGroupId() != null && !service.getGroupId().equals(nailService.get().getGroupId())) {
                    Optional<NailService> group = nailServiceRepository.findById(service.getGroupId());
                    if (group.isPresent()) {
                        nailService.get().setGroup(group.get());
                        isUpdate = true;
                    }
                }
                if (isUpdate) {
                    nailServiceRepository.saveAndFlush(nailService.get());
                    messages.addInfo("The service has been updated.");
                    result.put("service", nailService);
                } else {
                    messages.addInfo("Nothing change.");
                }
            } else {
                messages.addError("Cannot find this service data. It may have been deleted.");
            }
        } else {
            messages.addError("Cannot find this service data. It may have been deleted.");
        }
        result.put("messages", messages);
        return new ResponseEntity(result, HttpStatus.OK);
    }

    //------------------- Delete a NailService --------------------------------------------------------

    @DeleteMapping("/services/{id}")
    public ResponseEntity deleteNailService(@PathVariable("id") long id, @RequestParam(required = false, value = "") final Long storeId) {
        nailServiceRepository.deleteById(id);
        Messages messages = new Messages();
        messages.addInfo("The service has been deleted.");
        return new ResponseEntity(messages, HttpStatus.OK);
    }

    /************************CustomerServices**********************/
    //-------------------Retrieve All CustomerServices--------------------------------------------------------

    @GetMapping("/customers/{id}/customerServices/date/{date}")
    public ResponseEntity<List<NailCustomerService>> listAllNailCustomerServicesByCustomer(
            @PathVariable("id") long id,
            @PathVariable("date") String date //date will have format YYYYMMDD
    ) {
        //TODO: Will implement this later
        List<NailCustomerService> customerServices = nailCustomerServiceRepository.findByNailCustomerId(id);
        if(customerServices.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);//You many decide to return HttpStatus.NOT_FOUND
        }
        return new ResponseEntity<>(customerServices, HttpStatus.OK);
    }

    //-------------------Retrieve Single NailCustomerService--------------------------------------------------------
    @GetMapping("/customers/{id}/customerServices/{csId}")
    public ResponseEntity<NailCustomerService> getNailCustomerService(
            @PathVariable("id") long id,
            @PathVariable("csId") long csId
    ) {
        //TODO: Will implement this later
        Optional<NailCustomerService> customerService = nailCustomerServiceRepository.findById(csId);
        if (customerService.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(customerService.get(), HttpStatus.OK);
    }



    //-------------------Create a NailCustomerService--------------------------------------------------------
    @PostMapping("/customers/{id}/customerServices")
    public ResponseEntity<NailCustomerService> addNailCustomerService(
            @RequestBody NailCustomerService customerService,
            @PathVariable("id") Long id,
            @RequestParam(required = false, value = "") final Long serviceId
    ) {
        Optional<NailCustomer> customer = nailCustomerRepository.findById(id);
        Optional<NailService> service = null;
        if (serviceId != null && serviceId > 0) {
            service = nailServiceRepository.findById(serviceId);
            if (service.isPresent() && customer.isPresent()) {
                customerService.setNailCustomer(customer.get());
                customerService.setNailService(service.get());
                customerService.setPrice(service.get().getPrice());
                nailCustomerServiceRepository.saveAndFlush(customerService);
                return new ResponseEntity<>(customerService, HttpStatus.CREATED);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PostMapping("/customers/customerServices")
    public ResponseEntity<Map> addNailCustomerService(
            HttpServletRequest request,
            @RequestBody Map inputData,
            @RequestParam(required = false, value = "") final Long storeId,
            @RequestParam(required = false, value = "") final String appointment,
            @RequestParam(required = false, value = "") final String currentDate
    ) throws Exception {

        Map<String, Object> result = null;
        LocalDateTime date = LocalDateTime.parse(currentDate, WebUtil.DEFAULT_LOCAL_DATETIME_FORMAT);
        if ("Y".equals(appointment)) {
            result = posNailService.checkInAppointmentCustomer(inputData, storeId, date);
        } else {
            result = posNailService.addNailCustomerService(inputData, storeId, date);
        }

        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @RequestMapping("/customers/makeAppointment")
    public ResponseEntity<Map> makeAppointment(
            @RequestBody Map inputData,
            @RequestParam(required = false, value = "") final Long storeId
    ) throws Exception {

        Map<String, Object> result = null;
        result = posNailService.makeAppointment(inputData, storeId);

        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    //------------------- Update a NailCustomerService --------------------------------------------------------

    @PutMapping("/customers/{id}/customerServices/{csId}")
    public ResponseEntity<NailCustomerService> updateNailCustomerService(
            @PathVariable("id") long id,
            @PathVariable("csId") long csId,
            @RequestBody NailCustomerService customerService,
            @RequestParam(required = false, value = "") final Long serviceId
    ) {
        Optional<NailCustomerService> currentNailCustomerService = null;
        boolean hasChange = false;
        try {
            currentNailCustomerService = nailCustomerServiceRepository.findById(csId);
            if (currentNailCustomerService.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            if (customerService.getServiceDate() != null && !customerService.getServiceDate().equals(currentNailCustomerService.get().getServiceDate())) {
                currentNailCustomerService.get().setServiceDate(customerService.getServiceDate());
                hasChange = true;
            }
            if (customerService.getPrice() != (currentNailCustomerService.get().getPrice())) {
                currentNailCustomerService.get().setPrice(customerService.getPrice());
                hasChange = true;
            }

            if (serviceId != null && serviceId > 0) {
                Optional<NailService> service = nailServiceRepository.findById(serviceId);
                if (service.isPresent()) {
                    currentNailCustomerService.get().setNailService(service.get());
                    if (currentNailCustomerService.get().getPrice() <= 0) {
                        currentNailCustomerService.get().setPrice(service.get().getPrice());
                    }
                    hasChange = true;
                }
            }
            if (hasChange) {
                nailCustomerServiceRepository.saveAndFlush(currentNailCustomerService.get());
            }

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>(currentNailCustomerService.get(), HttpStatus.OK);
    }

    @PutMapping("/customers/{id}/customerServices")
    public ResponseEntity<List<NailCustomerService>> updateNailCustomerServices(
            @PathVariable("id") long id,
            @RequestBody List<NailCustomerService> customerServices
    ) {
        Optional<NailCustomerService> currentNailCustomerService = null;
        try {
            boolean hasChange = false;
            for (NailCustomerService customerService: customerServices) {
                currentNailCustomerService = nailCustomerServiceRepository.findById(customerService.getId());
                if (currentNailCustomerService.isPresent()) {
                    if (customerService.getServiceDate() != null && !customerService.getServiceDate().equals(currentNailCustomerService.get().getServiceDate())) {
                        currentNailCustomerService.get().setServiceDate(customerService.getServiceDate());
                        hasChange = true;
                    }
                    if (customerService.getPrice() != currentNailCustomerService.get().getPrice()) {
                        currentNailCustomerService.get().setPrice(customerService.getPrice());
                        hasChange = true;
                    }
                    if (hasChange) {
                        nailCustomerServiceRepository.saveAndFlush(currentNailCustomerService.get());
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>(customerServices, HttpStatus.OK);
    }

    //------------------- Delete a NailCustomerService --------------------------------------------------------
    @DeleteMapping("/customers/{id}/customerServices/{csId}")
    public ResponseEntity<NailCustomerService> deleteNailCustomerService(
            @PathVariable("id") long id,
            @PathVariable("csId") long csId
    ) throws Exception {
        nailCustomerServiceRepository.deleteById(csId);
        return new ResponseEntity<>(HttpStatus.OK);
    }


    /************************EmployeeServices**********************/
    //-------------------Retrieve All EmployeeServices--------------------------------------------------------
    @GetMapping("/employees/{id}/employeeServices/date/{date}")
    public ResponseEntity<List<NailEmployeeService>> listAllNailEmployeeServicesByEmployee(
            @PathVariable("id") long id,
            @PathVariable("date") String date //date will have format YYYYMMDD
    ) {
        //TODO: Will implement this later
        List<NailEmployeeService> employeeServices = nailEmployeeServiceRepository.findByEmployeeId(id);
        if(employeeServices.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);//You many decide to return HttpStatus.NOT_FOUND
        }
        return new ResponseEntity<>(employeeServices, HttpStatus.OK);
    }


    //-------------------Retrieve Single NailEmployeeService--------------------------------------------------------

    @GetMapping("/employees/{id}/employeeServices/{esId}")
    public ResponseEntity<NailEmployeeService> getNailEmployeeService(
            @PathVariable("id") long id,
            @PathVariable("esId") long esId
    ) {
        //TODO: Will implement this later
        Optional<NailEmployeeService> employeeService = nailEmployeeServiceRepository.findById(esId);
        if (employeeService.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(employeeService.get(), HttpStatus.OK);
    }



    //-------------------Create a NailEmployeeService--------------------------------------------------------

    @PostMapping("/employees/{id}/employeeServices")
    public ResponseEntity<NailEmployeeService> addNailEmployeeService(
            @RequestBody NailEmployeeService employeeService,
            @PathVariable("id") Long id,
            @RequestParam(required = false, value = "") final Long customerServiceId
    ) {
        Optional<NailEmployee> employee = nailEmployeeRepository.findById(id);
        Optional<NailCustomerService> customerService = null;
        if (customerServiceId != null && customerServiceId > 0 && employee.isPresent()) {
            customerService = nailCustomerServiceRepository.findById(customerServiceId);
            customerService.ifPresent(employeeService::setNailCustomerService);
            employeeService.setNailEmployee(employee.get());
            nailEmployeeServiceRepository.saveAndFlush(employeeService);
            return new ResponseEntity<>(employeeService, HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    //------------------- Update a NailEmployeeService --------------------------------------------------------

    @PutMapping("/employees/{id}/employeeServices/{esId}")
    public ResponseEntity<NailEmployeeService> updateNailEmployeeService(
            @PathVariable("id") long id,
            @PathVariable("esId") long esId,
            @RequestBody NailEmployeeService employeeService
    ) {
        Optional<NailEmployeeService> currentNailEmployeeService = null;
        try {
            boolean hasChange = false;
            currentNailEmployeeService = nailEmployeeServiceRepository.findById(esId);
            if (currentNailEmployeeService.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            if (employeeService.getServicePrice() != currentNailEmployeeService.get().getServicePrice()) {
                currentNailEmployeeService.get().setServicePrice(employeeService.getServicePrice());
                hasChange = true;
            }
            if (employeeService.getTipPrice() != currentNailEmployeeService.get().getTipPrice()) {
                currentNailEmployeeService.get().setTipPrice(employeeService.getTipPrice());
                hasChange = true;
            }

            if (hasChange) {
                nailEmployeeServiceRepository.saveAndFlush(currentNailEmployeeService.get());
            }

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>(currentNailEmployeeService.get(), HttpStatus.OK);
    }

    //------------------- Delete a NailEmployeeService --------------------------------------------------------
    @DeleteMapping("/employees/{eid}/employeeServices/{esId}")
    public ResponseEntity<NailEmployeeService> deleteNailEmployeeService(
            @PathVariable("eid") long id,
            @PathVariable("esId") long esId
    ) {
        nailEmployeeServiceRepository.deleteById(esId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    /************************Appointments**********************/
    //-------------------Retrieve All Appointments--------------------------------------------------------

    @GetMapping("/appointments")
    public ResponseEntity <List<NailCustomerAppointment>> listAllNailAppointmentsByDate(
            @RequestParam(required = false, value = "") final Long storeId,
            @RequestParam(required = false, value = "") final String startDate,
            @RequestParam(required = false, value = "") final String endDate
    ) throws Exception {
        LocalDate localStartDate = LocalDate.parse(startDate, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDateTime localStartDateTime = localStartDate.atStartOfDay();
        LocalDate localEndDate = LocalDate.parse(endDate, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDateTime localEndDateTime = localEndDate.atTime(LocalTime.MAX);

        List<NailCustomerAppointment> appointments = nailCustomerAppointmentRepository.findByCustomerAppointmentsByDate(localStartDateTime, localEndDateTime, storeId);
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }


    //-------------------Retrieve Single NailCustomerAppointment--------------------------------------------------------

    @GetMapping("/appointments/{id}")
    public ResponseEntity<NailCustomerAppointment> getNailCustomerAppointment(
            @PathVariable("id") long id,
            @RequestParam(required = false, value = "") final Long storeId,
            @RequestParam(required = false, value = "") final String date
    ) {
        Optional<NailCustomerAppointment> appointment = nailCustomerAppointmentRepository.findById(id);
        return appointment.map(nailCustomerAppointment -> new ResponseEntity<>(nailCustomerAppointment, HttpStatus.OK)).orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }



    //-------------------Create a NailCustomerAppointment--------------------------------------------------------

    @PostMapping("/appointments/")
    public ResponseEntity<NailCustomerAppointment> createNailCustomerAppointment(@RequestBody Map appointment,  UriComponentsBuilder ucBuilder, @RequestParam(required = false, value = "") final Long storeId) throws Exception {
        NailCustomerAppointment customerAppointment = new NailCustomerAppointment();
        Optional<NailStore> nailStore = nailStoreRepository.findById(storeId);
        nailStore.ifPresent(customerAppointment::setStore);

        long customerId = Long.parseLong(String.valueOf(appointment.get("customerId")));
        Optional<NailCustomer> nailCustomer = nailCustomerRepository.findById(customerId);
        if (nailCustomer.isPresent()) {
            customerAppointment.setNailCustomer(nailCustomer.get());
        } else {
            throw new ResourceNotFoundException("Customer not found");
        }

        long employeeId = Long.parseLong(String.valueOf(appointment.get("employeeId")));
        Optional<NailEmployee> nailEmployee = nailEmployeeRepository.findById(employeeId);
        if (nailEmployee.isPresent()) {
            customerAppointment.setNailEmployee(nailEmployee.get());
        } else {
            throw new ResourceNotFoundException("Employee not found");
        }

        LocalDateTime startDate = LocalDateTime.parse(String.valueOf(appointment.get("startDate")), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        LocalDateTime endDate = LocalDateTime.parse(String.valueOf(appointment.get("endDate")), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        customerAppointment.setStartTime(startDate);
        customerAppointment.setEndTime(endDate);
        if (appointment.get("note") != null) {
            customerAppointment.setCustomerNote(String.valueOf(appointment.get("note")));
        }
        nailCustomerAppointmentRepository.saveAndFlush(customerAppointment);
        return new ResponseEntity<>(customerAppointment, HttpStatus.CREATED);
    }

    //------------------- Update a NailCustomerAppointment --------------------------------------------------------
    @PutMapping("/appointments/{id}")
    public ResponseEntity<NailCustomerAppointment> updateNailCustomerAppointment(@PathVariable("id") long id, @RequestBody NailCustomerAppointment appointment, @RequestParam(required = false, value = "") final Long storeId) {
        Optional<NailCustomerAppointment> currentNailCustomerAppointment = nailCustomerAppointmentRepository.findById(id);

        if (currentNailCustomerAppointment.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
//TODO: need update
//        if (appointment.getFirstName() != null && !appointment.getFirstName().equals(currentNailCustomerAppointment.getFirstName())) {
//            currentNailCustomerAppointment.setFirstName(appointment.getFirstName());
//        }
//        if (appointment.getLastName() != null && !appointment.getLastName().equals(currentNailCustomerAppointment.getLastName())) {
//            currentNailCustomerAppointment.setLastName(appointment.getLastName());
//        }
//        if (appointment.getPhone() != null && !appointment.getPhone().equals(currentNailCustomerAppointment.getPhone())) {
//            currentNailCustomerAppointment.setPhone(appointment.getPhone());
//        }
//        if (appointment.getEmail() != null && !appointment.getEmail().equals(currentNailCustomerAppointment.getEmail())) {
//            currentNailCustomerAppointment.setEmail(appointment.getEmail());
//        }
//        if (appointment.getActive() != null && !appointment.getActive().equals(currentNailCustomerAppointment.getActive())) {
//            currentNailCustomerAppointment.setActive(appointment.getActive());
//        }
//        if (appointment.getStatus() != null && !appointment.getStatus().equals(currentNailCustomerAppointment.getStatus())) {
//            currentNailCustomerAppointment.setStatus(appointment.getStatus());
//        }

        nailCustomerAppointmentRepository.saveAndFlush(currentNailCustomerAppointment.get());
        return new ResponseEntity<>(currentNailCustomerAppointment.get(), HttpStatus.OK);
    }

    //------------------- Delete a NailCustomerAppointment --------------------------------------------------------
    @DeleteMapping("/appointments/{id}")
    public ResponseEntity deleteNailCustomerAppointment(HttpServletRequest request, @PathVariable("id") long id,
                                                        @RequestParam(required = false, value = "") final Long storeId,
                                                        @RequestParam(required = false, value = "") final String currentDate
    ) throws Exception {
        Optional<NailCustomerAppointment> appointment = nailCustomerAppointmentRepository.findById(id);
        if (appointment.isEmpty()) {
            System.out.println("Unable to delete. NailCustomerAppointment with id " + id + " not found");
            return new ResponseEntity(HttpStatus.NOT_FOUND);
        } else {
            // Only delete customer services and employee services if it is in the future.
            // We don't delete appointment in the past because it relates to pricing...
            LocalDateTime dateTime = LocalDateTime.parse(currentDate, WebUtil.DEFAULT_LOCAL_DATETIME_FORMAT);
            if (appointment.get().getStartTime().isAfter(dateTime)) {
                Optional<NailCustomer> customer = nailCustomerRepository.findById(appointment.get().getCustomerId());
                if (customer.isPresent()) {
                    customer.get().setCheckIn(null);
                    customer.get().setStatus(null);
                }
                nailCustomerAppointmentRepository.delete(appointment.get());
                return new ResponseEntity(appointment, HttpStatus.OK);
            } else {
                Messages messages = new Messages();
                messages.addError("Cannot delete the old appointment");
                return new ResponseEntity(messages, HttpStatus.GONE);
            }
        }
//        return new ResponseEntity(HttpStatus.OK);
    }

    /**
     *
     * Get the employee from the store
     * Get the current customer
     * Get all current customer service
     *    Assign employee to each customer service
     *
     * @param id
     * @param customerId
     * @return Map: {
     *     employeeServices
     * }
     */
    @PostMapping("/employees/{id}/addEmployeeToCustomer/{customerId}")
    public ResponseEntity<List<NailEmployeeService>> addNailEmployeeToCustomer(
            HttpServletRequest request,
            @PathVariable("id") Long id,
            @PathVariable("customerId") Long customerId,
            @RequestParam(required = false, value = "") final Long customerServiceId,
            @RequestParam(required = false, value = "") final Long storeId,
            @RequestParam(required = false, value = "") final String startDate,
            @RequestParam(required = false, value = "") final String endDate
    ) {
        Optional<NailEmployee> employee = nailEmployeeRepository.findById(id);
        List<NailCustomerService> customerServices = null;
        try {
            if (customerServiceId != null && customerServiceId > 0) {
                customerServices = new ArrayList<>();
                Optional<NailCustomerService> customerService = nailCustomerServiceRepository.findById(customerServiceId);
                if (customerService.isPresent()) {
                    customerServices.add(customerService.get());
                }
            } else {
                LocalDateTime localStartDate = LocalDateTime.parse(startDate, WebUtil.DEFAULT_LOCAL_DATETIME_FORMAT);
                LocalDateTime localEndDate = LocalDateTime.parse(endDate, WebUtil.DEFAULT_LOCAL_DATETIME_FORMAT);

                customerServices = nailCustomerServiceRepository.findByCustomerServicesByDateByCustomer(localStartDate, localEndDate, customerId, storeId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        List<NailEmployeeService> employeeServices = new ArrayList<>();
        for (NailCustomerService cs : customerServices) {
            NailEmployeeService employeeService = new NailEmployeeService();
            employee.ifPresent(employeeService::setNailEmployee);
            employeeService.setNailCustomerService(cs);
            employeeService.setServicePrice(cs.getPrice());
            nailEmployeeServiceRepository.saveAndFlush(employeeService);
            employeeServices.add(employeeService);
        }
        return new ResponseEntity<>(employeeServices, HttpStatus.CREATED);
    }



    /**
     *
     * Get the service from the store
     * Get the current customer
     * Create a customer service from the information
     *
     * @param id
     * @param customerId
     * @return Map: {
     *     employeeServices
     * }
     */
    @PostMapping("/services/{id}/addServiceToCustomer/{customerId}")
    public ResponseEntity<NailCustomerService> addNailServiceToCustomer(
            HttpServletRequest request,
            @PathVariable("id") Long id,
            @PathVariable("customerId") Long customerId,
            @RequestParam(required = false, value = "") final Long storeId,
            @RequestParam(required = false, value = "") final String currentDate
    ) {
        Optional<NailCustomer> customer = nailCustomerRepository.findById(customerId);
        Optional<NailService> service = nailServiceRepository.findById(id);
        NailCustomerService customerService = new NailCustomerService();
        if (service.isPresent() && customer.isPresent()) {
            customerService.setNailCustomer(customer.get());
            customerService.setNailService(service.get());
            customerService.setPrice(service.get().getPrice());
            LocalDateTime localCurrentDate = LocalDateTime.parse(currentDate, WebUtil.DEFAULT_LOCAL_DATETIME_FORMAT);
            customerService.setServiceDate(localCurrentDate);
            nailCustomerServiceRepository.saveAndFlush(customerService);
        }

        return new ResponseEntity<>(customerService, HttpStatus.CREATED);
    }

    /**
     * Create a customer payment
     *
     * @param id
     * @return Map: {
     *     employeeServices
     * }
     */
    @PostMapping("/customers/{id}/checkout")
    public ResponseEntity<Map> createCustomerPayment(
            HttpServletRequest request,
            @PathVariable("id") Long id,
            @RequestBody Map inputData,
//            @RequestBody NailCustomerPayment payment,
            @RequestParam(required = false, value = "") final Long storeId,
            @RequestParam(required = false, value = "") final String currentDate
    ) throws Exception {
        LocalDateTime date =  LocalDateTime.parse(currentDate, DateTimeFormatter.ofPattern(WebUtil.POS_DATETIME_FORMAT));
        Map result = posNailService.submitCustomerPayment(id, storeId, inputData, date);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }


//    protected NailCustomer findCustomer (Long id, String email, String phone, Long storeId) {
//        NailCustomer customer = null;
//        if (id != null && id > 0) {
//            customer = serviceLocator.getNailCustomerDao().findByIdByStore(id, storeId);
//        }
//        EmailValidator emailValidator = EmailValidator.getInstance();
//        if (customer == null && StringUtils.isNotEmpty(email) && emailValidator.isValid(email)) {
//            customer = serviceLocator.getNailCustomerDao().findUniqueByStore("email", email, storeId);
//        }
//        if (customer == null && StringUtils.isNotEmpty(phone)){
//            customer = serviceLocator.getNailCustomerDao().findUniqueByStore("phone", phone, storeId);
//        }
//        return customer;
//    }
//
//    protected NailStore getCurrentStore(HttpServletRequest request, HttpServletResponse response) throws Exception {
//        NailStore nailStore = null;
//        Long storeId = null;
//        if (request.getParameter("storeId") != null && StringUtils.isNumeric(request.getParameter("storeId"))) {
//            storeId = new Long(request.getParameter("storeId"));
//        } else {
//            Cookie storeCookieId = SessionUtil.findCookie(request, STORE_ID_COOKIE);
//            if (storeCookieId != null && StringUtils.isNumeric(storeCookieId.getValue())) {
//                storeId = new Long(storeCookieId.getValue());
//            }
//        }
//
//        if (storeId != null) {
//            nailStore = (NailStore) ServiceLocatorHolder.getServiceLocator().getCacheData().getCommonCache("STORE_" + storeId);
//            if (nailStore == null) {
//                nailStore = serviceLocator.getNailStoreDao().findById(storeId);
//            }
//        } else {
//            List stores = this.serviceLocator.getNailStoreDao().findAll(ServiceLocatorHolder.getServiceLocator().getSystemContext().getSite().getId());
//            if (stores != null) {
//                if (stores.size() == 1) {
//                    nailStore = (NailStore) stores.get(0);
//                    ServiceLocatorHolder.getServiceLocator().getCacheData().addCommonCache("STORE_" + nailStore.getId(), nailStore);
//                    SessionUtil.createCookie(request, response, STORE_ID_COOKIE, nailStore.getId()+"", 10*365*24*60*60);
//                }
//            } else {
//                throw new NailsException ("No stores available");
//            }
//
//        }
//
//        return nailStore;
//    }

    //-------------------Create a NailCustomer--------------------------------------------------------

    @PostMapping("/errorLog")
    public ResponseEntity<ErrorLog> createErrorLog(@RequestBody Map inputData, @RequestParam(required = false, value = "") final Long storeId) {
        ErrorLog errorLog = new ErrorLog();
        errorLog.setRootCause(String.valueOf(inputData.get("rootCause")));
        ObjectMapper objectMapper = new ObjectMapper();
        String json = null;
        try {
            json = objectMapper.writeValueAsString(inputData.get("data"));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        errorLog.setDataSession(json);
        errorLog.setStoreId(storeId);
        errorLogRepository.saveAndFlush(errorLog);
        return new ResponseEntity<>(errorLog, HttpStatus.CREATED);
    }



//    @RequestMapping(value = {"/search/NailCustomer.json"}, method = RequestMethod.GET)
//    public
//    @ResponseBody
//    List<NailCustomer> searchCustomers(@RequestParam(required = false, value = "") final String phone, @RequestParam(required = false, value = "") final String email) throws Exception {
//        Site site = ServiceLocatorHolder.getServiceLocator().getSystemContext().getSite();
//        List stores = this.serviceLocator.getNailStoreDao().findAll(site.getId());
//        NailStore nailStore = null;
//        List<NailCustomer> nailCustomers = null;
//        if (stores != null && stores.size() > 0) {
//            nailStore = (NailStore) stores.get(0);
//            Map<String, Object> map = new HashMap<String, Object>();
//            map.put("store.id", nailStore.getId());
//            if (!StringUtils.isEmpty(phone)) {
//                map.put("phone", phone);
//            }
//            if (!StringUtils.isEmpty(email)) {
//                map.put("email", email);
//            }
//
//            nailCustomers = this.serviceLocator.getNailCustomerDao().findSuggestionCustomers(phone, email, nailStore.getId(), 5);
//        }
//        return nailCustomers;
//    }







//    @GetMapping("/users/{userId}/stocks")
//    public List<UserStock> getAllStocksByUserId(@PathVariable(value = "userId") Long userId) {
//        return userStockRepository.findByUser(userId);
//    }
//
//    @PostMapping("/users/{userId}/stock/{symbol}")
//    public UserStock addUserStock(@PathVariable Long userId, @PathVariable String symbol) {
//        User user = userRepository.getOne(userId);
//        UserStock userStock = new UserStock();
//        userStock.setUser(user);
//        userStock.setSymbol(symbol);
//        return userStockRepository.save(userStock);
//    }
//
//    @DeleteMapping("/users/{userId}/stock/{symbol}")
//    public ResponseEntity<?> deleteUserStock(@PathVariable Long userId, @PathVariable String symbol) {
//        userStockRepository.findByUserAndStock(userId, symbol).ifPresent(s -> userStockRepository.delete(s));
//        return ResponseEntity.ok().build();
//    }
//
//    /**
//     * Return current price of user's stocks
//     *
//     * @param userId
//     * @param pageable
//     * @return
//     */
//    @GetMapping("/users/{userId}/stocks/price")
//    public Page<StockDailyPrice> getCurrentPriceUserStocks(@PathVariable(value = "userId") Long userId,
//                                                           Pageable pageable) {
//        return stockDailyPriceRepository.findByUserId(userId, Utils.getCalendarWithoutTime().getTime(), pageable);
//    }
//
//    /***************************************************************************************************/
//
//    @GetMapping("/stocks/{symbol}/price")
//    public StockDailyPrice getCurrentStockPrice(@PathVariable(value = "symbol") String symbol) {
//        return stockDailyPriceRepository.findBySymbolAnDate(symbol, Utils.getCalendarWithoutTime().getTime());
//    }
//
//    @GetMapping("/stocks/{symbol}/{date}/price")
//    public StockDailyPrice getCurrentStockPrice(@PathVariable(value = "symbol") String symbol, @PathVariable(value = "date") String date) {
//        return stockDailyPriceRepository.findBySymbolAnDate(symbol, Utils.getCalendarWithoutTime(date).getTime());
//    }
//
//    @GetMapping("/stocks")
//    public Page<Stock> getAllStocks(Pageable pageable) {
//        return stockRepository.findAll(pageable);
//    }
//
//    @PostMapping("/stocks")
//    public Stock createStock(@RequestBody Stock stock) {
//        return stockRepository.findBySymbol(stock.getSymbol()).orElseGet(() -> {
//            //save the stock
//            Stock s = stockRepository.save(stock);
//            //Load price history using jms
//            priceService.importHistoryPrice(stock.getSymbol(), false);
//            return s;
//        });
//    }
//
//    @PutMapping("/stocks/{stockId}")
//    public Stock updateStock(@PathVariable Long stockId, @RequestBody Stock stockRequest) {
//        return stockRepository.findById(stockId).map(stock -> {
//            if (stock.getName() == null || stock.getName() != null && !stock.getName().equals(stockRequest.getName())) {
//                stock.setName(stockRequest.getName());
//            }
//            if (stock.getExchange() == null || stock.getExchange() != null && !stock.getExchange().equals(stockRequest.getExchange())) {
//                stock.setExchange(stockRequest.getExchange());
//            }
//            return stockRepository.save(stock);
//        }).orElseThrow(() -> new ResourceNotFoundException("Not Found", "Stock " + stockId + " not found", null, null));
//    }
//
//    @GetMapping("/stocks/{stockId}")
//    public Stock getStock(@PathVariable Long stockId) {
//        return stockRepository.findById(stockId).orElseThrow(() -> new ResourceNotFoundException("Not Found", "StockId " + stockId + " not found", null, null));
//    }
//
//    @GetMapping("/stocks/symbol/{symbol}")
//    public Stock getStock(@PathVariable String symbol) {
//        return stockRepository.findBySymbol(symbol).orElseThrow(() -> new ResourceNotFoundException("Not Found", "Stock " + symbol + " not found", null, null));
//    }
//
//    @DeleteMapping("/stocks/{stockId}")
//    public ResponseEntity<?> deleteStock(@PathVariable Long stockId) {
//        return stockRepository.findById(stockId).map(stock -> {
//            stockRepository.delete(stock);
//            return ResponseEntity.ok().build();
//        }).orElseThrow(() -> new ResourceNotFoundException("Not Found", "StockId " + stockId + " not found", null, null));
//    }
//
//    /*TODO: Implement cache to improve performance*/
//    Map<String, Map<String, Object>> watchListData = new HashMap<String, Map<String, Object>>();
//
//    @GetMapping("/users/{userId}/watchlist")
//    public Map getWatchList(@PathVariable Long userId) {
//        Map<String, Map<String, Object>> result = new HashMap<String, Map<String, Object>>();
//        List<StockPriceDiff1DayHistory> stockPriceHistories = new ArrayList<>();
//        List<StockPriceHistory> stockPriceDiffNDays = new ArrayList<>();
//        userStockRepository.findByUser(userId).forEach(userStock -> {
//
//            Map<String, Object> watchSymbol = watchListData.get(userStock.getSymbol());
//            if (watchSymbol == null) {
//                watchSymbol = new HashMap<>();
//                Stock stock = stockRepository.findBySymbol(userStock.getSymbol()).orElse(null);
//                Calendar calendar = Utils.getCalendarWithoutTime();
//                Calendar startCalendar = Utils.getCalendarWithoutTime();
//                startCalendar.add(Calendar.DAY_OF_YEAR, -30);
//                List<StockDailyPrice> stockDailyPrices = stockDailyPriceRepository.findBySymbolAnDate(userStock.getSymbol(), startCalendar.getTime(), calendar.getTime());
//
//                //History price different each day
//                StockPriceDiff1DayHistory stockPriceDiff1DayHistory = new StockPriceDiff1DayHistory(stockDailyPrices);
//                stockPriceHistories.add(stockPriceDiff1DayHistory);
//
//                //History price different N days
//                StockPriceHistory stockPriceHistory = new StockPriceHistory(stockDailyPrices);
//                stockPriceDiffNDays.add(stockPriceHistory);
//
//                watchSymbol.put("stock", stock);
//                watchSymbol.put("stockPriceHistories", stockPriceHistories);
//                watchSymbol.put("stockPriceDiffNDays", stockPriceDiffNDays);
//
//                watchListData.put(userStock.getSymbol(), watchSymbol);
//            }
//            result.put(userStock.getSymbol(), watchSymbol);
//        });
//
//        return result;
//    }
//
//    ////////////////////////////START ORDER///////////////////////////////////////
//
//    @RequestMapping("/diffndays")
//    public String stockPrice(Model model) {
//        Iterator<Stock> stocks = stockRepository.findAll().iterator();
//        List<StockPriceHistory> stockPriceHistories = new ArrayList<>();
//        while (stocks.hasNext()) {
//            Stock stock = stocks.next();
//            Calendar calendar = Utils.getCalendarWithoutTime();
//            Calendar startCalendar = Utils.getCalendarWithoutTime();
//            startCalendar.add(Calendar.DAY_OF_YEAR, -150);
//            List<StockDailyPrice> stockDailyPrices = stockDailyPriceRepository.findBySymbolAnDate(stock.getSymbol(), startCalendar.getTime(), calendar.getTime());
//            StockPriceHistory stockPriceHistory = new StockPriceHistory(stockDailyPrices);
//            //Fix issue in the case stockDailyPrices is empty
//            if (StringUtils.isEmpty(stockPriceHistory.getSymbol())) {
//                stockPriceHistory.setSymbol(stock.getSymbol());
//            }
//            stockPriceHistories.add(stockPriceHistory);
//        }
//
//        stockPriceHistories.sort(new Comparator<StockPriceHistory>() {
//            @Override
//            public int compare(StockPriceHistory lhs, StockPriceHistory rhs) {
//                // -1 - less than, 1 - greater than, 0 - equal, all inverse for descending
//                return (lhs.getDiff4days() + lhs.getDiff5days()) > (rhs.getDiff4days() + rhs.getDiff5days()) ? 1 : -1;
//            }
//        });
//
//        model.addAttribute("stockPriceHistories", stockPriceHistories);
//        model.addAttribute("trades", getTradeMap());
//        return "diffndays";
//    }
//
//    @RequestMapping("/daily")
//    public String stockDiff1DayPrice(Model model, @RequestParam(required = false, name = "sort") String sort, @RequestParam(required = false, name = "diff") Integer diff) {
//
//        Iterator<Stock> stocks = stockRepository.findAll().iterator();
//        List<StockPriceDiff1DayHistory> stockPriceHistories = new ArrayList<>();
//        while (stocks.hasNext()) {
//            Stock stock = stocks.next();
//            Calendar calendar = Utils.getCalendarWithoutTime();
//            Calendar startCalendar = Utils.getCalendarWithoutTime();
//            startCalendar.add(Calendar.DAY_OF_YEAR, -50);
//            List<StockDailyPrice> stockDailyPrices = stockDailyPriceRepository.findBySymbolAnDate(stock.getSymbol(), startCalendar.getTime(), calendar.getTime());
//            StockPriceDiff1DayHistory stockPriceHistory = new StockPriceDiff1DayHistory(stockDailyPrices);
//            if (diff != null && diff > 0) {
//                stockPriceHistory.setTotalPercentDiff(diff);
//            }
//            stockPriceHistories.add(stockPriceHistory);
//        }
//
//        if ("Y".equals(sort)) {
//            Collections.sort(stockPriceHistories, new Comparator<StockPriceDiff1DayHistory>() {
//                @Override
//                public int compare(StockPriceDiff1DayHistory lhs, StockPriceDiff1DayHistory rhs) {
//                    // -1 - less than, 1 - greater than, 0 - equal, all inversed for descending
//                    return lhs.getDiff1() > rhs.getDiff1() ? 1 : -1;
//                }
//            });
//        } else {
//            Collections.sort(stockPriceHistories, new Comparator<StockPriceDiff1DayHistory>() {
//                @Override
//                public int compare(StockPriceDiff1DayHistory lhs, StockPriceDiff1DayHistory rhs) {
//                    // -1 - less than, 1 - greater than, 0 - equal, all inversed for descending
//                    return lhs.getNegativeAmount() > rhs.getNegativeAmount() ? 1 : -1;
//                }
//            });
//        }
//
//        model.addAttribute("stockPriceHistories", stockPriceHistories);
//        model.addAttribute("trades", getTradeMap());
//        return "daily";
//    }
//
//    /**
//     * Suggest buying stock based on these features:
//     * - Decrease price today (x2): x
//     * - Decrease price last 5 recent days: y
//     * - Decrease price last 10 recent days: z
//     * <p>
//     * Rating = 2x + y + z
//     *
//     * @return
//     */
//    @RequestMapping("/suggestion")
//    public String stockSuggestion(Model model) {
//        Iterator<Stock> stocks = stockRepository.findAll().iterator();
//        List<StockPriceDiff1DayHistory> stockPriceHistories = new ArrayList<>();
//        while (stocks.hasNext()) {
//            Stock stock = stocks.next();
//            Calendar calendar = Utils.getCalendarWithoutTime();
//            Calendar startCalendar = Utils.getCalendarWithoutTime();
//            startCalendar.add(Calendar.DAY_OF_YEAR, -50);
//            List<StockDailyPrice> stockDailyPrices = stockDailyPriceRepository.findBySymbolAnDate(stock.getSymbol(), startCalendar.getTime(), calendar.getTime());
//            StockPriceDiff1DayHistory stockPriceHistory = new StockPriceDiff1DayHistory(stockDailyPrices);
//            //Fix issue in the case stockDailyPrices is empty
//            if (StringUtils.isEmpty(stockPriceHistory.getSymbol())) {
//                stockPriceHistory.setSymbol(stock.getSymbol());
//            }
//            stockPriceHistories.add(stockPriceHistory);
//        }
//        Collections.sort(stockPriceHistories, new Comparator<StockPriceDiff1DayHistory>() {
//            @Override
//            public int compare(StockPriceDiff1DayHistory lhs, StockPriceDiff1DayHistory rhs) {
//                // -1 - less than, 1 - greater than, 0 - equal, all inversed for descending
//                return lhs.getTotalDecrease() > rhs.getTotalDecrease() ? 1 : -1;
//            }
//        });
//
//        model.addAttribute("stockPriceHistories", stockPriceHistories);
//        model.addAttribute("trades", getTradeMap());
//        return "daily";
//
//    }
//
//    @RequestMapping("/reload")
//    public String reloadMonthly() {
////        taskScheduler.schedule(tasks.importMonthlyPrice(), new Date()); // schedule task for current time
//        priceService.importHistoryPrice(false);
//        return "redirect:/";
//    }
//
//    @RequestMapping("/reload/daily")
//    public String reloadDaily() {
//        //get all stocks
//        List<String> ls = new ArrayList<>();
//        for (Iterator<Stock> i = stockRepository.findAll().iterator(); i.hasNext(); ) {
//            ls.add(i.next().getSymbol());
//        }
//        priceService.importStockPrice(ls);
//        log.info("Import daily Price " + new Date());
//
//        //TODO: Implement if need
//        //notifyForStockCanBeSold();
//        return "redirect:/";
//    }
//
//    @RequestMapping("/reloadhistory")
//    public String reloadHistory() {
//        priceService.importHistoryPrice(true);
//        return "redirect:/";
//    }
//
//
//    ///////////////////////////BACK UP/////////////////////////////////////////
//
//    @RequestMapping(value = "/trade/stockdailyprice", method = RequestMethod.GET)
//    public String listStockDailyPrice(Model model) {
//        model.addAttribute("stockdailyprices", stockDailyPriceRepository.findAll());
//        return "connect/stockdailyprice";
//    }
//
//    public Map getTradeMap() {
//        Map<String, String> trades = new HashMap<>();
//        for (Stock stock : stockRepository.findAll()) {
//            trades.put(stock.getSymbol(), stock.getName());
//        }
//        return trades;
//    }
//
//    //////////////////////////////////Login/Logout///////////////////////////////////
////    @RequestMapping(value = "/login", method = RequestMethod.GET)
////    public String login(){
////        return "login";
////    }
//
//
//    @RequestMapping(value = "stocks.json", method = RequestMethod.GET)
//    public
//    @ResponseBody
//    Map findAllStocks() throws Exception {
////        Stock stock = new Stock();
////        stock.setName("Apple");
////        stock.setSymbol("AAPL");
////        stockRepository.save(stock);
////
////        log.info("Saved Stock - id: " + stock.getId());
////
////        stock = new Stock();
////        stock.setName("TESLA");
////        stock.setSymbol("TSLA");
////        stockRepository.save(stock);
//        List<Stock> stocks = IteratorUtils.toList(stockRepository.findAll().iterator());
//        Map result = new HashMap();
//        result.put("draw", 1);
//        result.put("recordsTotal", stocks.size());
//        result.put("recordsFiltered", stocks.size());
//        result.put("data", stocks);
//        return result;
//    }
//
//    @RequestMapping(value = "test.json", method = RequestMethod.GET)
//    public
//    @ResponseBody
//    Map test() throws Exception {
//        Calendar calendar = Utils.getCalendarWithoutTime();
//        Calendar startCalendar = Utils.getCalendarWithoutTime();
//        startCalendar.add(Calendar.DAY_OF_YEAR, -150);
//        List<Double> stockDailyPrices = stockDailyPriceRepository.findPriceBySymbolAndDate("TSLA", startCalendar.getTime(), calendar.getTime());
//        Map result = new HashMap();
//        result.put("draw", 1);
//        result.put("recordsTotal", stockDailyPrices.size());
//        result.put("recordsFiltered", stockDailyPrices.size());
//        result.put("data", stockDailyPrices);
//        return result;
//    }

}
