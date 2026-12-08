package kelly.car_wash_system.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kelly.car_wash_system.service.DashBoardService;

@RestController 
@RequestMapping (value = "/api/DashBoard")
public class DashBoardController {
    @Autowired 
    private DashBoardService dashBoardService;

    @GetMapping (value = "/summary")

    public ResponseEntity<Map<String,Long>>getDashBoardSummary(){

        Map<String,Long>message=dashBoardService.getDashBoardSummary();
        return ResponseEntity.ok(message);
    }

}
