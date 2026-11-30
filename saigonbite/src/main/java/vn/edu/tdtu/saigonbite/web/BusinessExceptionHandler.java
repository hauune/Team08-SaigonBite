package vn.edu.tdtu.saigonbite.web;

import static vn.edu.tdtu.saigonbite.application.ApplicationSupport.*;

import java.time.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import vn.edu.tdtu.saigonbite.application.*;
import vn.edu.tdtu.saigonbite.domain.*;

@ControllerAdvice
public class BusinessExceptionHandler {
  @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
  String error(RuntimeException e, Model m) {
    m.addAttribute("message", e.getMessage());
    return "problem";
  }
}
