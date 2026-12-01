package no.nordicbit.railtrack.api;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RootRedirectController {

    @GetMapping("/")
    public String rotTilWeb() {
        return "redirect:/web/";
    }

    @GetMapping({"/felt", "/felt/"})
    public String feltPwa() {
        return "forward:/felt/index.html";
    }
}
