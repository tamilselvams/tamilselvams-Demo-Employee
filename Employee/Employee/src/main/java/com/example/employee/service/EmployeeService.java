package com.example.employee.service;


import com.example.employee.entity.Employee;
import com.example.employee.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class EmployeeService {

   @Autowired
   private EmployeeRepository employeeRepository;



    public Employee createEmployee(Employee employee){

        return employeeRepository.save(employee);
    }


    public List<Employee> getAllEmployee(){

        return employeeRepository.findAll();
    }


    public Employee updateEmployee(Employee employee, Long id) {

        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id " + id));


        existingEmployee.setName(employee.getName());


        return employeeRepository.save(existingEmployee);
    }


    public void deleteEmployee(Long id){

         employeeRepository.deleteById(id);
    }


}
