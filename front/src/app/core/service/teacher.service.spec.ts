import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { expect } from '@jest/globals';
import { Teacher } from '../models/teacher.interface';
import { TeacherService } from './teacher.service';

describe('TeacherService', () => {
  let service: TeacherService;
  let http: HttpTestingController;

  const teacher: Teacher = {
    id: 3,
    firstName: 'Alex',
    lastName: 'Martin',
    createdAt: new Date('2025-01-01'),
    updatedAt: new Date('2025-01-02'),
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(TeacherService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('requests all teachers and returns the list', () => {
    // all() doit faire un GET sur la collection des professeurs.
    let response: Teacher[] | undefined;
    service.all().subscribe(teachers => (response = teachers));

    const request = http.expectOne('api/teacher');
    expect(request.request.method).toBe('GET');
    request.flush([teacher]);

    expect(response).toEqual([teacher]);
  });

  it('requests a teacher by id and returns the teacher data', () => {
    // detail() doit utiliser l'identifiant reçu et retourner le professeur trouvé.
    let response: Teacher | undefined;
    service.detail('3').subscribe(teacherResponse => (response = teacherResponse));

    const request = http.expectOne('api/teacher/3');
    expect(request.request.method).toBe('GET');
    request.flush(teacher);

    expect(response).toEqual(teacher);
  });
});
