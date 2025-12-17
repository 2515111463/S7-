package org.example;

import com.github.s7connector.api.DaveArea;
import com.github.s7connector.api.S7Connector;
import com.github.s7connector.api.factory.S7ConnectorFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class S7Client {
    private S7Connector initConnect(String ip, int port) {
        return S7ConnectorFactory.buildTCPConnector()
                .withHost(ip)
                .withPort(port)
                .withTimeout(10000)
                .withRack(0)
                .withSlot(1)
                .build();
    }

    // ==================== Bool 专用 ====================
    public void writeBool(String ip, int port, int areaNumber, int byteOffset, int bitOffset, boolean value) {
        S7Connector conn = initConnect(ip, port);
        try {
            // 1. 读当前字节
            byte[] current = conn.read(DaveArea.DB, areaNumber, 1, byteOffset);
            // 2. 修改目标位
            if (value) {
                current[0] |= (1 << bitOffset);   // 置1
            } else {
                current[0] &= ~(1 << bitOffset);  // 清0
            }
            // 3. 写回整个字节
            conn.write(DaveArea.DB, areaNumber, byteOffset, current);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeQuietly(conn);
        }
    }

    public boolean readBool(String ip, int port, int areaNumber, int byteOffset, int bitOffset) {
        S7Connector conn = initConnect(ip, port);
        try {
            byte[] data = conn.read(DaveArea.DB, areaNumber, 1, byteOffset);
            return (data[0] & (1 << bitOffset)) != 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            closeQuietly(conn);
        }
    }

    // ==================== Int 专用 ====================
    public void writeInt(String ip, int port, int areaNumber, int offset, int value) {
        S7Connector conn = initConnect(ip, port);
        try {
            byte[] bytes = {
                    (byte) ((value >> 8) & 0xFF), // 高字节
                    (byte) (value & 0xFF)        // 低字节
            };
            conn.write(DaveArea.DB, areaNumber, offset, bytes);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeQuietly(conn);
        }
    }

    public int readInt(String ip, int port, int areaNumber, int offset) {
        S7Connector conn = initConnect(ip, port);
        try {
            byte[] data = conn.read(DaveArea.DB, areaNumber, 2, offset);
            return ((data[0] & 0xFF) << 8) | (data[1] & 0xFF);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        } finally {
            closeQuietly(conn);
        }
    }

    // ==================== Real 专用 ====================
    public void writeFloat(String ip, int port, int areaNumber, int offset, float value) {
        S7Connector conn = initConnect(ip, port);
        try {
            int bits = Float.floatToIntBits(value);
            byte[] bytes = {
                    (byte) ((bits >> 24) & 0xFF),
                    (byte) ((bits >> 16) & 0xFF),
                    (byte) ((bits >> 8) & 0xFF),
                    (byte) (bits & 0xFF)
            };
            conn.write(DaveArea.DB, areaNumber, offset, bytes);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeQuietly(conn);
        }
    }

    public float readFloat(String ip, int port, int areaNumber, int offset) {
        S7Connector conn = initConnect(ip, port);
        try {
            byte[] data = conn.read(DaveArea.DB, areaNumber, 4, offset);
            int bits = ((data[0] & 0xFF) << 24) |
                    ((data[1] & 0xFF) << 16) |
                    ((data[2] & 0xFF) << 8) |
                    (data[3] & 0xFF);
            return Float.intBitsToFloat(bits);
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0f;
        } finally {
            closeQuietly(conn);
        }
    }

    // ==================== String 专用 ====================
    public void writeString(String ip, int port, int areaNumber, int offset, String value) {
        S7Connector conn = initConnect(ip, port);
        try {
            byte[] buffer = new byte[258]; // STRING[256] = 258 bytes
            if (value != null && !value.isEmpty()) {
                byte[] strBytes = value.getBytes(StandardCharsets.UTF_8);
                int len = Math.min(strBytes.length, 255); // 最多255字符
                buffer[0] = (byte) len; // 长度字节
                System.arraycopy(strBytes, 0, buffer, 1, len);
            }
            conn.write(DaveArea.DB, areaNumber, offset, buffer);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeQuietly(conn);
        }
    }

    public String readString(String ip, int port, int areaNumber, int offset) {
        S7Connector conn = initConnect(ip, port);
        try {
            byte[] data = conn.read(DaveArea.DB, areaNumber, 258, offset);
            int len = data[0] & 0xFF; // 长度字节
            if (len == 0) return "";
            return new String(data, 1, len, StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        } finally {
            closeQuietly(conn);
        }
    }

    // ==================== 通用关闭 ====================
    private void closeQuietly(S7Connector conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (IOException ignored) {}
        }
    }
}