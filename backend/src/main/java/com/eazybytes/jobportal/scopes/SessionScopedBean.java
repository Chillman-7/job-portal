package com.eazybytes.jobportal.scopes;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

@Component
@SessionScope
@Getter
@Setter
public class SessionScopedBean {

    private String username;

    public SessionScopedBean(){

        System.out.println("Session Scope Bean Created");
    }
}
