package com.insureflow.shared.system;

import org.springframework.boot.info.BuildProperties;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
class SystemController {

    private final SystemInfo info;

    SystemController(BuildProperties build, Environment environment) {
        String[] profiles = environment.getActiveProfiles();
        this.info = new SystemInfo("InsureFlow", build.getVersion(), profiles.length == 0 ? "local" : profiles[0]);
    }

    @GetMapping("/info")
    SystemInfo info() {
        return info;
    }
}
