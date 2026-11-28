package com.hospital.doctor.service;

import com.hospital.common.ApiResponse;
import com.hospital.common.CursorUtils;
import com.hospital.common.DomainException;
import com.hospital.common.ErrorCode;
import com.hospital.doctor.dto.CreateDoctorRequest;
import com.hospital.doctor.dto.DoctorDto;
import com.hospital.doctor.dto.HeatmapDto;
import com.hospital.doctor.dto.UpdateDoctorRequest;
import com.hospital.doctor.entity.Doctor;
import com.hospital.doctor.entity.DoctorStatus;
import com.hospital.doctor.repository.DoctorRepository;
import com.hospital.timeslot.entity.TimeSlot;
import com.hospital.timeslot.repository.TimeSlotRepository;
import jakarta.persistence.criteria.Predicate;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DoctorService {

    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), 4326);

    private final DoctorRepository doctorRepository;
    private final TimeSlotRepository timeSlotRepository;

    public DoctorService(DoctorRepository doctorRepository, TimeSlotRepository timeSlotRepository) {
        this.doctorRepository = doctorRepository;
        this.timeSlotRepository = timeSlotRepository;
    }

    @Transactional
    public DoctorDto create(CreateDoctorRequest req) {
        Doctor doctor = new Doctor();
        doctor.setName(req.name());
        doctor.setSpecialization(req.specialization());
        doctor.setConsultationFee(req.consultationFee());
        doctor.setStatus(req.status());
        doctor.setDepartmentId(req.departmentId());
        if (req.latitude() != null && req.longitude() != null) {
            doctor.setLocation(GEOMETRY_FACTORY.createPoint(
                    new Coordinate(req.longitude(), req.latitude())));
        }
        return DoctorDto.from(doctorRepository.save(doctor));
    }

    @Transactional
    public DoctorDto update(UUID id, UpdateDoctorRequest req) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new DomainException(
                        ErrorCode.DOCTOR_NOT_FOUND, "Doctor not found: " + id));
        if (req.name() != null) {
            doctor.setName(req.name());
        }
        if (req.specialization() != null) {
            doctor.setSpecialization(req.specialization());
        }
        if (req.consultationFee() != null) {
            doctor.setConsultationFee(req.consultationFee());
        }
        if (req.status() != null) {
            doctor.setStatus(req.status());
        }
        if (req.departmentId() != null) {
            doctor.setDepartmentId(req.departmentId());
        }
        if (req.latitude() != null && req.longitude() != null) {
            doctor.setLocation(GEOMETRY_FACTORY.createPoint(
                    new Coordinate(req.longitude(), req.latitude())));
        }
        return DoctorDto.from(doctorRepository.save(doctor));
    }

    public DoctorDto findById(UUID id) {
        return doctorRepository.findById(id)
                .map(DoctorDto::from)
                .orElseThrow(() -> new DomainException(ErrorCode.DOCTOR_NOT_FOUND, "Doctor not found: " + id));
    }

    public Map<UUID, DoctorDto> findByIds(List<UUID> ids) {
        return doctorRepository.findByIdIn(ids).stream()
                .collect(Collectors.toMap(Doctor::getId, DoctorDto::from));
    }

    public ApiResponse<List<DoctorDto>> list(
            DoctorStatus status,
            String category,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String sortField,
            String order,
            int limit,
            String afterCursor
    ) {
        String effectiveSort = (sortField != null && !sortField.isBlank()) ? sortField : "id";
        boolean asc = !"desc".equalsIgnoreCase(order);

        String lastId = null;
        String lastSortValue = null;
        if (afterCursor != null && !afterCursor.isBlank()) {
            String decoded = CursorUtils.decode(afterCursor);
            String[] parts = decoded.split("\\|", 2);
            lastId = parts[0];
            if (parts.length > 1) {
                lastSortValue = parts[1];
            }
        }

        final String fLastId = lastId;
        final String fLastSortValue = lastSortValue;
        final String fEffectiveSort = effectiveSort;

        Specification<Doctor> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(root.get("specialization"), category));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("consultationFee"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("consultationFee"), maxPrice));
            }

            if (fLastId != null && fLastSortValue != null && !"id".equals(fEffectiveSort)) {
                // Use typed comparison for BigDecimal fields
                if ("consultationFee".equals(fEffectiveSort) || "consultation_fee".equals(fEffectiveSort)) {
                    BigDecimal lastVal = new BigDecimal(fLastSortValue);
                    Predicate gt = asc
                            ? cb.greaterThan(root.get("consultationFee"), lastVal)
                            : cb.lessThan(root.get("consultationFee"), lastVal);
                    Predicate eqAndGtId = cb.and(
                            cb.equal(root.get("consultationFee"), lastVal),
                            asc ? cb.greaterThan(root.get("id").as(String.class), fLastId)
                                : cb.lessThan(root.get("id").as(String.class), fLastId)
                    );
                    predicates.add(cb.or(gt, eqAndGtId));
                } else {
                    Predicate gt = asc
                            ? cb.greaterThan(root.get(fEffectiveSort).as(String.class), fLastSortValue)
                            : cb.lessThan(root.get(fEffectiveSort).as(String.class), fLastSortValue);
                    Predicate eqAndGtId = cb.and(
                            cb.equal(root.get(fEffectiveSort).as(String.class), fLastSortValue),
                            asc ? cb.greaterThan(root.get("id").as(String.class), fLastId)
                                : cb.lessThan(root.get("id").as(String.class), fLastId)
                    );
                    predicates.add(cb.or(gt, eqAndGtId));
                }
            } else if (fLastId != null) {
                predicates.add(asc
                        ? cb.greaterThan(root.get("id").as(String.class), fLastId)
                        : cb.lessThan(root.get("id").as(String.class), fLastId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = Sort.by(asc ? Sort.Direction.ASC : Sort.Direction.DESC, effectiveSort)
                .and(Sort.by(asc ? Sort.Direction.ASC : Sort.Direction.DESC, "id"));

        // Fetch limit+1 at DB level to detect has_more without loading full table
        List<Doctor> results = doctorRepository.findAll(spec, PageRequest.of(0, limit + 1, sort)).getContent();

        boolean hasMore = results.size() > limit;
        List<Doctor> page = hasMore ? results.subList(0, limit) : results;

        String nextCursor = null;
        if (hasMore) {
            Doctor last = page.get(page.size() - 1);
            String sortVal = getSortValue(last, effectiveSort);
            nextCursor = CursorUtils.encode(last.getId() + "|" + sortVal);
        }

        return ApiResponse.of(page.stream().map(DoctorDto::from).toList(), hasMore, nextCursor);
    }

    private String getSortValue(Doctor d, String field) {
        return switch (field) {
            case "name" -> d.getName();
            case "specialization" -> d.getSpecialization();
            case "consultationFee", "consultation_fee" -> d.getConsultationFee().toPlainString();
            case "status" -> d.getStatus().name();
            default -> d.getId().toString();
        };
    }

    public HeatmapDto heatmap(UUID doctorId, String weekParam) {
        doctorRepository.findById(doctorId)
                .orElseThrow(() -> new DomainException(ErrorCode.DOCTOR_NOT_FOUND, "Doctor not found: " + doctorId));

        String[] parts = weekParam.split("-W");
        if (parts.length != 2) {
            throw new DomainException(ErrorCode.INVALID_DATE_RANGE,
                    "Invalid week format. Use YYYY-Www e.g. 2026-W48");
        }
        int year, week;
        try {
            year = Integer.parseInt(parts[0]);
            week = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            throw new DomainException(ErrorCode.INVALID_DATE_RANGE,
                    "Invalid week format. Use YYYY-Www e.g. 2026-W48");
        }

        LocalDate monday;
        try {
            monday = LocalDate.of(year, 1, 4)
                    .with(IsoFields.WEEK_OF_WEEK_BASED_YEAR, week)
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        } catch (Exception e) {
            throw new DomainException(ErrorCode.INVALID_DATE_RANGE,
                    "Invalid week number " + week + " for year " + year + ". Use YYYY-Www e.g. 2026-W48");
        }
        LocalDate sunday = monday.plusDays(6);

        List<TimeSlot> slots = timeSlotRepository.findByDoctorIdAndSlotDateBetween(doctorId, monday, sunday);

        String[] dayKeys = {"MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"};
        Map<String, List<Integer>> grid = new LinkedHashMap<>();
        for (String key : dayKeys) {
            Integer[] hours = new Integer[24];
            Arrays.fill(hours, 0);
            grid.put(key, new ArrayList<>(Arrays.asList(hours)));
        }

        for (TimeSlot slot : slots) {
            if (!slot.isAvailable()) {
                continue;
            }
            DayOfWeek dow = slot.getSlotDate().getDayOfWeek();
            String key = dow.name().substring(0, 3);
            int hour = slot.getStartTime().getHour();
            grid.get(key).set(hour, 1);
        }

        return new HeatmapDto(doctorId, weekParam, grid);
    }
}
