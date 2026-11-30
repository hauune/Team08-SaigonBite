package vn.edu.tdtu.saigonbite.domain;

import java.util.*;

public record Quote(
    Cart cart,
    List<Line> lines,
    long subtotal,
    long quiet,
    long discount,
    long fee,
    long total,
    double distance,
    Long voucherId) {}
