package com.kafka.api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kafka.api.service.KafkaProducerService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/kafka")
@Slf4j
public class KafkaController {

    private final KafkaProducerService producer;

    public KafkaController(KafkaProducerService producer){
        this.producer = producer;
    }

    @PostMapping("/send")
    public String sendMessage(@RequestParam String message){

        producer.sendMessage(message);
        
        return "Message sent to Kafka : " + message;
    }

    @GetMapping("/welcome")
    public String welcome() {
        return "Welcome to Kafka API";
    }
}
