package htw.berlin.webtech.urlaubsplaner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WetterController {

    @Autowired
    WetterService service;

    @GetMapping("/wetter")
    public Wetter getWetter(@RequestParam("ort") String ort) {
        return service.getWetter(ort);
    }
}