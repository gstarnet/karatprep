package com.gstarnet.karatprep.data;

import java.math.BigDecimal;
import java.time.LocalDate;

record Invoice(String id, LocalDate dueDate, BigDecimal amount) {}
