package com.example.loantracker.data

fun Loan.toLoanEntity(): LoanEntity {
    return LoanEntity(
        id = id,
        personName = personName,
        amount = amount,
        type = type,
        date = date,
        dueDate = dueDate,
        isPaid = isPaid,
        remarks = remarks
    )
}
