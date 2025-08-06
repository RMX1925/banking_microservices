package com.banking.loan.mapper;

import com.banking.loan.dto.LoanApplicationDto;
import com.banking.loan.dto.LoanResponseDto;
import com.banking.loan.entity.Loan;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-06-23T08:54:13+0530",
    comments = "version: 1.6.2, compiler: javac, environment: Java 21.0.5 (JetBrains s.r.o.)"
)
@Component
public class LoanMapperImpl implements LoanMapper {

    @Override
    public Loan toEntity(LoanApplicationDto dto) {
        if ( dto == null ) {
            return null;
        }

        Loan loan = new Loan();

        loan.setUserId( dto.getUserId() );
        loan.setAccountId( dto.getAccountId() );
        loan.setLoanType( dto.getLoanType() );
        loan.setPrincipalAmount( dto.getPrincipalAmount() );
        loan.setInterestRate( dto.getInterestRate() );
        loan.setTermMonths( dto.getTermMonths() );
        loan.setPurpose( dto.getPurpose() );
        loan.setDescription( dto.getDescription() );

        return loan;
    }

    @Override
    public LoanResponseDto toResponseDto(Loan loan) {
        if ( loan == null ) {
            return null;
        }

        LoanResponseDto loanResponseDto = new LoanResponseDto();

        loanResponseDto.setId( loan.getId() );
        loanResponseDto.setLoanNumber( loan.getLoanNumber() );
        loanResponseDto.setUserId( loan.getUserId() );
        loanResponseDto.setAccountId( loan.getAccountId() );
        loanResponseDto.setLoanType( loan.getLoanType() );
        loanResponseDto.setPrincipalAmount( loan.getPrincipalAmount() );
        loanResponseDto.setOutstandingAmount( loan.getOutstandingAmount() );
        loanResponseDto.setInterestRate( loan.getInterestRate() );
        loanResponseDto.setTermMonths( loan.getTermMonths() );
        loanResponseDto.setStatus( loan.getStatus() );
        loanResponseDto.setPurpose( loan.getPurpose() );
        loanResponseDto.setDescription( loan.getDescription() );
        loanResponseDto.setCreatedAt( loan.getCreatedAt() );
        loanResponseDto.setUpdatedAt( loan.getUpdatedAt() );
        loanResponseDto.setApprovedAt( loan.getApprovedAt() );
        loanResponseDto.setDisbursedAt( loan.getDisbursedAt() );

        return loanResponseDto;
    }
}
