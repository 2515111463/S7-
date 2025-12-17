package org.example;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class S7Controller {

    private final S7Client s7Client = new S7Client();

    @GetMapping("/")
    public String index(Model model) {
        return "index";
    }

    // ========== Int ==========
    @PostMapping("/read/int")
    @ResponseBody
    public String readInt(@RequestParam String ip,
                          @RequestParam int port,
                          @RequestParam int db,
                          @RequestParam int offset) {
        try {
            int value = s7Client.readInt(ip, port, db, offset);
            return String.valueOf(value);
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    @PostMapping("/write/int")
    @ResponseBody
    public String writeInt(@RequestParam String ip,
                           @RequestParam int port,
                           @RequestParam int db,
                           @RequestParam int offset,
                           @RequestParam int value) {
        try {
            s7Client.writeInt(ip, port, db, offset, value);
            return "OK";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    // ========== Float ==========
    @PostMapping("/read/float")
    @ResponseBody
    public String readFloat(@RequestParam String ip,
                            @RequestParam int port,
                            @RequestParam int db,
                            @RequestParam int offset) {
        try {
            float value = s7Client.readFloat(ip, port, db, offset);
            return String.valueOf(value);
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    @PostMapping("/write/float")
    @ResponseBody
    public String writeFloat(@RequestParam String ip,
                             @RequestParam int port,
                             @RequestParam int db,
                             @RequestParam int offset,
                             @RequestParam float value) {
        try {
            s7Client.writeFloat(ip, port, db, offset, value);
            return "OK";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    // ========== Bool ==========
    @PostMapping("/read/bool")
    @ResponseBody
    public String readBool(@RequestParam String ip,
                           @RequestParam int port,
                           @RequestParam int db,
                           @RequestParam int byteOffset,
                           @RequestParam int bitOffset) {
        try {
            boolean value = s7Client.readBool(ip, port, db, byteOffset, bitOffset);
            return String.valueOf(value);
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    @PostMapping("/write/bool")
    @ResponseBody
    public String writeBool(@RequestParam String ip,
                            @RequestParam int port,
                            @RequestParam int db,
                            @RequestParam int byteOffset,
                            @RequestParam int bitOffset,
                            @RequestParam boolean value) {
        try {
            s7Client.writeBool(ip, port, db, byteOffset, bitOffset, value);
            return "OK";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    // ========== String ==========
    @PostMapping("/read/string")
    @ResponseBody
    public String readString(@RequestParam String ip,
                             @RequestParam int port,
                             @RequestParam int db,
                             @RequestParam int offset) {
        try {
            String value = s7Client.readString(ip, port, db, offset);
            return value == null ? "" : value;
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    @PostMapping("/write/string")
    @ResponseBody
    public String writeString(@RequestParam String ip,
                              @RequestParam int port,
                              @RequestParam int db,
                              @RequestParam int offset,
                              @RequestParam String value) {
        try {
            s7Client.writeString(ip, port, db, offset, value);
            return "OK";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}