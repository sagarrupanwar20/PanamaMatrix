
package com.panamamatrix;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;

public class OffHeap2GBTest {

    public static void main(String[] args) {

        long memorySize = 2L * 1024 * 1024 * 1024;

        System.out.println("Requesting 2GB Off-Heap Memory...");

        try (Arena arena = Arena.ofConfined()) {

            MemorySegment segment = arena.allocate(memorySize);

            System.out.println("Allocated Memory: "
                    + segment.byteSize() / (1024 * 1024) + " MB");

            System.out.println("2GB Off-Heap Allocation Successful!");

            System.out.println("Press Enter to release memory...");

            System.in.read();

        } catch (OutOfMemoryError e) {
            System.out.println("2GB allocation failed: Insufficient memory.");
        } catch (Exception e) {
            System.out.println("Test failed: " + e.getMessage());
        }

        System.out.println("Arena closed. Off-Heap memory released.");
    }
}
