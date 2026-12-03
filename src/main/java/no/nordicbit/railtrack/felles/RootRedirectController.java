package no.nordicbit.railtrack.felles;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RootRedirectController {

    @GetMapping("/")
    public String root() {
        return "redirect:/web/";
    }

    @GetMapping({"/felt", "/felt/"})
    public String feltIndex() {
        return "forward:/felt/index.html";
    }
}
