package com.example.loantracker.data

fun LoanEntity.asLoan(): Loan {
    return Loan(
        id = id,
        personName = personName,
        amount = amount,
        date = date,
        dueDate = dueDate,
        isPaid = isPaid,
        remarks = remarks,
        type = type
    )
}
