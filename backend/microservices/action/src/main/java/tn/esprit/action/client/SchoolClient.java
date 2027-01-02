package tn.esprit.action.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "SCHOOL")
public interface SchoolClient {

    @GetMapping("/api/classes/{id}")
    Object findClass(@PathVariable("id") Long id);
}