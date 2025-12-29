package org.openjfx;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

public class Osascript {
    private static final String DEFAULT_ALERT = "pfctl: OK";
    private String cmd;
    private String alert;
    private List<String> response;

    private Osascript(String cmd) {
        this.cmd = cmd;
    }

    public static Osascript Cmd(String cmd) {
        return new Osascript(cmd);
    }

    public Osascript WithAlert(String alert) {
        this.alert = alert;
        return this;
    }

    public String Exec() {
        var msg = exec();

        DebugLog.Span()
            .WithTimestamp()
            .Append(cmd)
            .NewLine()
            .Append(String.join("\n", response))
            .NewLine()
            .Append(msg)
            .NewLine()
            .Save();

        return msg;
    }

    private String exec() {
        var pc = new ProcessBuilder(
                "osascript",
                "-e",
                "do shell script \"" + cmd + "\" with administrator privileges");

        try {
            var proc = pc.start();
            proc.waitFor();
            var input = new InputStreamReader(proc.getInputStream());
            var reader = new BufferedReader(input);
            response = reader.lines().toList();
        } catch (IOException e) {
            return "Error: could not read pfctl response.";
        } catch (InterruptedException e) {
            return "Error: pfctl process is aborted.";
        }

        return alert == null ? DEFAULT_ALERT : alert;
    }

    public List<String> GetResponseLines() {
        return response;
    }
}
