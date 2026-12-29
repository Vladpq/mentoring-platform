package com.github.valdpq.mentoringplatform.mentor;

import com.github.valdpq.mentoringplatform.student.Student;
import com.github.valdpq.mentoringplatform.student.StudentNotFoundException;
import com.github.valdpq.mentoringplatform.student.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

@RestController
@RequestMapping("/internal")
@RequiredArgsConstructor
public class InternalProfileController {

    private final MentorRepository mentorRepository;
    private final StudentRepository studentRepository;

    public record ProfileDto(Long id, String fullName) {
    }

    public record RatingRequest(int rating) {
    }

    @GetMapping("/mentors/{id}")
    public ProfileDto mentor(@PathVariable Long id) {
        Mentor mentor = mentorRepository.findById(id)
                .orElseThrow(() -> new MentorNotFoundException("Mentor not found"));

        return new ProfileDto(id, mentor.getFirstName() + " " + mentor.getLastName());
    }


    @GetMapping("/students/{id}")
    public ProfileDto student(@PathVariable Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found"));

        return new ProfileDto(id, student.getFirstName() + " " + student.getLastName());
    }

    @PostMapping("/mentors/{id}/rating")
    @Transactional
    public void addRating(@PathVariable Long id, @RequestBody RatingRequest request) {
        Mentor mentor = mentorRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new MentorNotFoundException("Mentor not found"));
        int count = mentor.getReviewsCount() + 1;
        BigDecimal sum = mentor.getAvgRating()
                .multiply(BigDecimal.valueOf(mentor.getReviewsCount()))
                .add(BigDecimal.valueOf(request.rating()));
        mentor.setReviewsCount(count);
        mentor.setAvgRating(sum.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP));
    }
}
