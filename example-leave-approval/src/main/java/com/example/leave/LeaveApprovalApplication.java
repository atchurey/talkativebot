package com.example.leave;

import com.example.leave.channels.LeaveConsole;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Scanner;

@SpringBootApplication
public class LeaveApprovalApplication {

    public static void main(String[] args) {
        try (ConfigurableApplicationContext application =
                     SpringApplication.run(LeaveApprovalApplication.class, args);
             Scanner console = new Scanner(System.in)) {

            LeaveConsole leaveConsole = application.getBean(LeaveConsole.class);
            leaveConsole.run(console);
        }
    }
}
