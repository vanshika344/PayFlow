package com.vanshika.PayFlow.webhook;

import org.springframework.web.bind.annotation.*;

@RestController
public class DemoReceiverController {

    @PostMapping("/demo/webhook")
    public void receive(@RequestBody String body,
                        @RequestHeader("X-PayFlow-Signature") String signature) {
        System.out.println("WEBHOOK RECEIVED " + body + " signature=" + signature);
    }
}