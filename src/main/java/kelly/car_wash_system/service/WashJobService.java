package kelly.car_wash_system.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.transaction.Transactional;
import kelly.car_wash_system.model.Customer;
import kelly.car_wash_system.model.JobStatus;
import kelly.car_wash_system.model.WashJob;
import kelly.car_wash_system.model.Washer;
import kelly.car_wash_system.repository.CustomerRepository;
import kelly.car_wash_system.repository.JobChargeRepository;
import kelly.car_wash_system.repository.WashJobRepository;
import kelly.car_wash_system.repository.WasherRepository;

@Service 
public class WashJobService {

    @Autowired 
    private WashJobRepository washJobRepo;
    @Autowired 
    private WasherRepository washerRepo;
    @Autowired 
    private CustomerRepository customerRepo;
    @Autowired 
    private JobChargeRepository jobChargeRepo;

    public String saveWashJob(WashJob washJob,UUID customerId,UUID washerId){


        Optional<Customer>custo=customerRepo.findById(customerId);

        if(custo.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"customer ID provided does not exist");
        }
    
        Optional<Washer>washeR=washerRepo.findById(washerId);

        if(washeR.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"washer ID provided does not exist");
        }

        if(washJob.getJobDate().isBefore(LocalDate.now())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"wash job date can not be in the past");
        }

        Boolean jobExists=washJobRepo.existsByWashers_IdAndJobDateAndStatusNot(washerId,washJob.getJobDate(),JobStatus.CANCELLED);
        
        if(jobExists){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"washer already has wash job on that date");
        }

        washJob.setCustomers(custo.get());
        washJob.setWashers(washeR.get());

        washJob.setStatus(JobStatus.BOOKED);
        washJobRepo.save(washJob);
        return "wash job saved successfully";


    }

    public String updateWashJob(WashJob washJob,UUID id,UUID customerId,UUID washerId){

        Optional<WashJob> washJ=washJobRepo.findById(id);

        if(washJ.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"washJob ID provided does not exist");
        }

        Optional<Customer>custo=customerRepo.findById(customerId);

        if(custo.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"customer ID provided does not exist");
        }
    
        Optional<Washer>washeR=washerRepo.findById(washerId);

        if(washeR.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"washer ID provided does not exist");
        }
        

        WashJob existingWashJob=washJ.get();
         existingWashJob.setJobDate(washJob.getJobDate());
         //existingWashJob.setStatus(washJob.getStatus());
         existingWashJob.setVehicleType(washJob.getVehicleType());

         Customer newCustomer=custo.get();
         existingWashJob.setCustomers(newCustomer);

         Washer newWasher=washeR.get();
         existingWashJob.setWashers(newWasher);

         washJobRepo.save(existingWashJob);
         return "washJob updated successfully";
    }

    public String deleteWashJob(UUID id){
       
        Optional<WashJob> washJ=washJobRepo.findById(id);

        if(washJ.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"washJob ID provided tobe deleted does not exist");
        }

        Boolean hasJobCharge=jobChargeRepo.existsByWashJobs(washJ.get());

        if(hasJobCharge){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"this washJob has Job Charge delete them first");
        }

        washJobRepo.deleteById(id);
        return "washJob deleted successfully";

    }

    public List<WashJob>displayAllWashJob(){
        return washJobRepo.findAll();
    }

    public Optional<WashJob>displayOneWashJob(UUID id){

        Optional<WashJob> washJ=washJobRepo.findById(id);

        if(washJ.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"washJob ID provided to displayed doesnt exist");
        }

        return washJobRepo.findById(id);
    }

    public List<WashJob>displayWashJobStatus(JobStatus status){
        return washJobRepo.findByStatusOrderByJobDateAsc(status);
    }

    public List<WashJob>displaywashJobDateBetween(LocalDate start,LocalDate end){
        return washJobRepo.findByJobDateBetweenOrderByJobDateAsc(start, end);
    }

    public String updateWashJobStatus(UUID id,JobStatus newStatus){

        WashJob washJ=washJobRepo.findById(id)
        .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"WashJob Id doent exist"));

        JobStatus currentStatus=washJ.getStatus();

        Boolean allowedStatus=(currentStatus==JobStatus.BOOKED 
            &&(newStatus==JobStatus.IN_PROGRESS 
            || newStatus==JobStatus.CANCELLED)) || (currentStatus==JobStatus.IN_PROGRESS 
            &&(newStatus==JobStatus.FINISHED || newStatus==JobStatus.CANCELLED)
            );

        if(!allowedStatus){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"can not change status from "+ currentStatus +" to "+newStatus);
        }
        
        washJ.setStatus(newStatus);
        washJobRepo.save(washJ);
        return "status updated successfully";
    }

    public List<Object[]>washJobPerStatus(){
        return washJobRepo.findByWashJobPerStatus();
    }

    @Transactional 
    public String cancelJobsByWasherAndDate(UUID washerId,LocalDate date){

        if(!washerRepo.existsById(washerId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"washer is absent");
        }
        
        int cancelled=washJobRepo.cancelJobsByWasherAndDate(JobStatus.CANCELLED, washerId, date, JobStatus.FINISHED);

        return cancelled +"washJobs cancelled";
    }

}
