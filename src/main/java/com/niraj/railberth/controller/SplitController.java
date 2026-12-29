package com.niraj.railberth.controller;

import com.niraj.railberth.model.Segment;
import com.niraj.railberth.service.SplitFinderService;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class SplitController {

    private static final Set<String> CLASSES = Set.of("SL", "3A", "2A", "1A", "3E", "CC");

    private final SplitFinderService finder;

    public SplitController(SplitFinderService finder) {
        this.finder = finder;
    }

    @GetMapping("/split")
    public List<List<Segment>> split(
            @RequestParam String train,
            @RequestParam String date,
            @RequestParam String cls) {
        if (!train.matches("\\d{5}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ट्रेन नंबर पाँच अंकों का होना चाहिए");
        }
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "तारीख गलत है");
        }
        if (!CLASSES.contains(cls)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "क्लास गलत है");
        }
        return finder.findSplits(train, date, cls);
    }
}