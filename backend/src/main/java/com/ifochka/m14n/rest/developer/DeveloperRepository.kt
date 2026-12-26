package com.ifochka.m14n.rest.developer

import org.springframework.data.jpa.repository.JpaRepository

interface DeveloperRepository : JpaRepository<Developer, String>
