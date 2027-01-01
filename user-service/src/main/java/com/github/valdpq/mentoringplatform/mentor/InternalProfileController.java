package com.github.valdpq.mentoringplatform.mentor;

import com.github.valdpq.mentoringplatform.student.Student;
import com.github.valdpq.mentoringplatform.student.StudentNotFoundException;
import com.github.valdpq.mentoringplatform.student.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal")
@RequiredArgsConstructor
public class InternalProfileController {

    private final MentorRepository mentorRepository;
    private final StudentRepository studentRepository;

    public record ProfileDto(Long id, String fullName) {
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
}
