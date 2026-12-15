package com.openclassrooms.starterjwt.mapper;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.dto.UserDto;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GeneratedMapperCoverageTest {




    // Vérifie les conversions MapStruct Teacher dans les deux sens, en liste et avec entrées nulles.
    @Test void teacherMapperCoversEntityDtoAndListConversions() {
        TeacherMapperImpl mapper = new TeacherMapperImpl();
        LocalDateTime timestamp = LocalDateTime.now();
        TeacherDto dto = new TeacherDto(1L, "Doe", "Jane", timestamp, timestamp);
        Teacher entity = mapper.toEntity(dto);

        assertEquals(1L, entity.getId());
        assertEquals("Doe", entity.getLastName());
        assertEquals("Jane", entity.getFirstName());
        assertEquals(timestamp, entity.getCreatedAt());
        assertEquals(timestamp, entity.getUpdatedAt());
        TeacherDto mappedDto = mapper.toDto(entity);
        assertEquals(dto.getId(), mappedDto.getId());
        assertEquals(dto.getLastName(), mappedDto.getLastName());
        assertEquals(dto.getFirstName(), mappedDto.getFirstName());
        assertEquals(dto.getCreatedAt(), mappedDto.getCreatedAt());
        assertEquals(dto.getUpdatedAt(), mappedDto.getUpdatedAt());
        assertEquals(1, mapper.toEntity(List.of(dto)).size());
        assertEquals(1, mapper.toDto(List.of(entity)).size());
        assertNull(mapper.toEntity((TeacherDto) null));
        assertNull(mapper.toDto((Teacher) null));
        assertNull(mapper.toEntity((List<TeacherDto>) null));
        assertNull(mapper.toDto((List<Teacher>) null));
    }

    // Vérifie les conversions MapStruct User dans les deux sens, en liste et avec entrées nulles.
    @Test void userMapperCoversEntityDtoAndListConversions() {
        UserMapperImpl mapper = new UserMapperImpl();
        LocalDateTime timestamp = LocalDateTime.now();
        UserDto dto = new UserDto(1L, "jane@example.com", "Doe", "Jane", true, "hash", timestamp, timestamp);
        User entity = mapper.toEntity(dto);

        assertEquals(1L, entity.getId());
        assertEquals("jane@example.com", entity.getEmail());
        assertEquals("Doe", entity.getLastName());
        assertEquals("Jane", entity.getFirstName());
        assertTrue(entity.isAdmin());
        assertEquals("hash", entity.getPassword());
        assertEquals(timestamp, entity.getCreatedAt());
        assertEquals(timestamp, entity.getUpdatedAt());
        UserDto mappedDto = mapper.toDto(entity);
        assertEquals(dto.getId(), mappedDto.getId());
        assertEquals(dto.getEmail(), mappedDto.getEmail());
        assertEquals(dto.getLastName(), mappedDto.getLastName());
        assertEquals(dto.getFirstName(), mappedDto.getFirstName());
        assertEquals(dto.isAdmin(), mappedDto.isAdmin());
        assertEquals(dto.getPassword(), mappedDto.getPassword());
        assertEquals(dto.getCreatedAt(), mappedDto.getCreatedAt());
        assertEquals(dto.getUpdatedAt(), mappedDto.getUpdatedAt());
        assertEquals(1, mapper.toEntity(List.of(dto)).size());
        assertEquals(1, mapper.toDto(List.of(entity)).size());
        assertNull(mapper.toEntity((UserDto) null));
        assertNull(mapper.toDto((User) null));
        assertNull(mapper.toEntity((List<UserDto>) null));
        assertNull(mapper.toDto((List<User>) null));
    }
}
