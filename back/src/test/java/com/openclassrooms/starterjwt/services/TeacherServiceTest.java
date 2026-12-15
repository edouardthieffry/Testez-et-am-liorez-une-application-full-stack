package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {
    @Mock TeacherRepository repository;
    @InjectMocks TeacherService service;












    // Vérifie que le service renvoie la liste fournie par le dépôt.
    @Test void findAllReturnsRepositoryResults() {
        List<Teacher> teachers = List.of(new Teacher());
        when(repository.findAll()).thenReturn(teachers);
        assertSame(teachers, service.findAll());
    }

    // Vérifie la recherche nullable pour un enseignant trouvé ou absent.
    @Test void findByIdReturnsTeacherOrNull() {
        Teacher teacher = new Teacher();
        when(repository.findById(1L)).thenReturn(Optional.of(teacher));
        when(repository.findById(2L)).thenReturn(Optional.empty());
        assertSame(teacher, service.findById(1L));
        assertNull(service.findById(2L));
    }

    // Vérifie que la recherche stricte signale un enseignant absent.
    @Test void getByIdThrowsWhenMissing() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.getById(1L));
    }
}
