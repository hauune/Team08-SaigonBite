package vn.edu.tdtu.saigonbite.domain;

import java.util.*;

public record Cart(
    long hubId,
    Map<Long, Integer> quantities,
    String recipient,
    String phone,
    String address,
    double latitude,
    double longitude,
    String voucher,
    Long orderId,
    long version) {}
