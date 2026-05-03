package com.example.stockmarket.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChaosController {

    @PostMapping("/chaos")
    public ResponseEntity<Void> chaos() {
        Thread shutdownThread = new Thread(() -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {

            }
            System.exit(0);
        });

        shutdownThread.start();

        return ResponseEntity.ok().build();
    }


}
