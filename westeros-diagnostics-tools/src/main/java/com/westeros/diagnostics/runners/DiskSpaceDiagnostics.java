package com.westeros.diagnostics.runners;

import com.westeros.diagnostics.services.contract.Diagnostics;
import org.springframework.stereotype.Component;

import java.io.File;

@Component
public class DiskSpaceDiagnostics implements IDiagnose {

    private static final long MIN_FREE_SPACE_BYTES = 150 * 1024 * 1024; // 150 MB
    private final File probeTarget = new File(System.getProperty("user.dir")).getAbsoluteFile();

    @Override
    public String getName() {
        return "DiskSpaceDiagnostics";
    }

    @Override
    public String getDescription() {
        return "Checks if there is enough free disk space on the server.";
    }

    @Override
    public Diagnostics run() {
        var diagnostics = new Diagnostics();
        diagnostics.setName(getName());
        diagnostics.setDescription(getDescription());

        try {
            var freeSpace = probeTarget.getFreeSpace();
            var hasEnoughSpace = freeSpace >= MIN_FREE_SPACE_BYTES;
            diagnostics.setSuccess(hasEnoughSpace);
            diagnostics.setErrorMessage(hasEnoughSpace ? null :
                    "Low disk space: " + freeSpace + " bytes available on " + probeTarget.getPath());
        } catch (Exception ex) {
            diagnostics.setSuccess(false);
            diagnostics.setErrorMessage(ex.getMessage());
        }

        return diagnostics;
    }
}
