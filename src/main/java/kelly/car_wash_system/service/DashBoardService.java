package kelly.car_wash_system.service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kelly.car_wash_system.model.JobStatus;
import kelly.car_wash_system.repository.CustomerRepository;
import kelly.car_wash_system.repository.JobChargeRepository;
import kelly.car_wash_system.repository.WashBayRepository;
import kelly.car_wash_system.repository.WashJobRepository;
import kelly.car_wash_system.repository.WasherRepository;

@Service 
public class DashBoardService {
    @Autowired 
    private WasherRepository washerRepo;
    @Autowired 
    private WashJobRepository washJobRepo;
    @Autowired 
    private JobChargeRepository jobChargeRepo;
    @Autowired 
    private WashBayRepository washBayRepo;
    @Autowired 
    private CustomerRepository customerRepo;

    public Map<String,Long>getDashBoardSummary(){

        Map<String,Long>summary=new LinkedHashMap<>();
         summary.put("Customers", customerRepo.count());
         summary.put("Washers", washerRepo.count());
         summary.put("freeWashBays",(long) washBayRepo.findByFreeWashBay().size());
         summary.put("jobs to day", washJobRepo.countByJobDate(LocalDate.now()));
         summary.put("Booked", washJobRepo.countByStatus(JobStatus.BOOKED));
         summary.put("JobCharges", jobChargeRepo.count());

         return summary;
    }

}
