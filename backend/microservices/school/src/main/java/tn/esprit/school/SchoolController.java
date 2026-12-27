package tn.esprit.school;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/classes")
public class SchoolController {

    private final TipClient tipClient;

    public SchoolController(TipClient tipClient) {
        this.tipClient = tipClient;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello World from School Microservice!";
    }

    @GetMapping("/with-tip")
    public String getSchoolWithTip() {
        return "School OK | Tip says: " + tipClient.getTipHello();
    }
}