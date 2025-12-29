package org.openjfx;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class DebugLog {
    private StringBuilder buffer;

    private DebugLog() {
        this.buffer = new StringBuilder();
    }

    public static DebugLog Span() {
        return new DebugLog();
    }

    public DebugLog WithTimestamp() {
        buffer.append(LocalDateTime.now().toString());
        buffer.append("\t");
        return this;
    }

    public DebugLog Append(String string) {
        buffer.append(string);
        return this;
    }

    public DebugLog NewLine() {
        buffer.append("\n");
        return this;
    }

    public void Save() {
        var log = new File("debug.log");
        try {
            var writer = new FileWriter(log, true);
            writer.append(buffer.toString());
            writer.close();
        } catch (IOException e) {
            // "Error: could not write debug.log";
        }
    }
}
