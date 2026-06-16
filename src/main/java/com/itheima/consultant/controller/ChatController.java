package com.itheima.consultant.controller;

import com.itheima.consultant.service.ConsultantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
public class ChatController {
    @Autowired
    private ConsultantService consultantService;
    // 阻塞式调用接口
//      @GetMapping("/chat")
//      public String chat(String message) {
//          String result = consultantService.chat(message);
//          return result;
//      }


    // 流式调用接口
    @GetMapping(value = "/chat", produces = "text/html;charset=utf-8")
    public Flux<String> chat(String memoryId, String message) {
        Flux<String> result = consultantService.chat(memoryId, message);
        return result;
    }

}
