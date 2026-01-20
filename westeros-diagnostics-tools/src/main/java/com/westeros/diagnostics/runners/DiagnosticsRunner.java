package com.westeros.diagnostics.runners;

import com.westeros.diagnostics.services.contract.Diagnostics;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DiagnosticsRunner implements IRunDiagnoses {

    private final List<IDiagnose> diagnoses;

    @Override
    public List<Diagnostics> runAll() {
        return diagnoses.stream()
                .map(this::executeSafe)
                .toList();
    }

    private Diagnostics executeSafe(IDiagnose diagnose) {
        try {
            var result = diagnose.run();
            var effective = result != null ? result : new Diagnostics();

            if (effective.getName() == null) {
                effective.setName(diagnose.getName());
            }
            if (effective.getDescription() == null) {
                effective.setDescription(diagnose.getDescription());
            }
            return effective;
        } catch (Exception ex) {
            var failed = new Diagnostics();
            failed.setName(diagnose.getName());
            failed.setDescription(diagnose.getDescription());
            failed.setSuccess(false);
            failed.setErrorMessage(ex.getMessage());
            return failed;
        }
    }
}
