package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {
    @Mock SessionRepository repository;
    @Mock UserRepository userRepository;
    @InjectMocks SessionService service;

    private Session session;
    private User user;

    @BeforeEach void setUp() {
        session = Session.builder().id(10L).name("Yoga").users(new ArrayList<>()).build();
        user = new User("a@b.c", "Doe", "Jane", "pw", false).setId(3L);
    }




































    @Test void createFindAndGetSession() {
        when(repository.save(session)).thenReturn(session);
        when(repository.findAll()).thenReturn(List.of(session));
        when(repository.findById(10L)).thenReturn(Optional.of(session));
        assertSame(session, service.create(session));
        assertEquals(List.of(session), service.findAll());
        assertSame(session, service.getById(10L));
    }

    @Test void getByIdThrowsWhenMissing() {
        when(repository.findById(10L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.getById(10L));
    }

    @Test void deleteLoadsAndDeletesSession() {
        when(repository.findById(10L)).thenReturn(Optional.of(session));
        service.delete(10L);
        verify(repository).delete(session);
    }

    @Test void updateUsesRequestedId() {
        Session replacement = Session.builder().name("Changed").build();
        when(repository.findById(10L)).thenReturn(Optional.of(session));
        when(repository.save(replacement)).thenReturn(replacement);
        assertSame(replacement, service.update(10L, replacement));
        assertEquals(10L, replacement.getId());
    }

    @Test void participateAddsUserAndSaves() {
        when(repository.findById(10L)).thenReturn(Optional.of(session));
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        service.participate(10L, 3L);
        assertEquals(List.of(user), session.getUsers());
        verify(repository).save(session);
    }

    @Test void participateFailsForMissingSessionOrUser() {
        when(repository.findById(10L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.participate(10L, 3L));
        when(repository.findById(10L)).thenReturn(Optional.of(session));
        when(userRepository.findById(3L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.participate(10L, 3L));
    }

    @Test void participateRejectsDuplicate() {
        session.getUsers().add(user);
        when(repository.findById(10L)).thenReturn(Optional.of(session));
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        assertThrows(BadRequestException.class, () -> service.participate(10L, 3L));
        verify(repository, never()).save(any());
    }

    @Test void leaveRemovesParticipantAndSaves() {
        session.getUsers().add(user);
        when(repository.findById(10L)).thenReturn(Optional.of(session));
        service.noLongerParticipate(10L, 3L);
        assertTrue(session.getUsers().isEmpty());
        verify(repository).save(session);
    }

    @Test void leaveFailsWhenSessionMissingOrUserNotParticipating() {
        when(repository.findById(10L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.noLongerParticipate(10L, 3L));
        when(repository.findById(10L)).thenReturn(Optional.of(session));
        assertThrows(BadRequestException.class, () -> service.noLongerParticipate(10L, 3L));
    }
}
