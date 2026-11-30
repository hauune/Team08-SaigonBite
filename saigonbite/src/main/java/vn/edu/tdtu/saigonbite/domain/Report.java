package vn.edu.tdtu.saigonbite.domain;

import java.util.*;

public record Report(List<String> headings, List<List<String>> rows, List<String> notes) {}
