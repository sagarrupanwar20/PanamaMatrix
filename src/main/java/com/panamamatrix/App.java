
package com.panamamatrix;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;

public class App {

    public static void main(String[] args) {

        try (Arena arena = Arena.ofConfined()) {

            long memorySize = 256L * 1024 * 1024;

            MemorySegment segment = arena.allocate(memorySize);

            segment.set(ValueLayout.JAVA_FLOAT, 0, 10.5f);
            segment.set(ValueLayout.JAVA_FLOAT, 4, 20.5f);
            segment.set(ValueLayout.JAVA_FLOAT, 8, 30.5f);

            System.out.println("Off-Heap Memory Values:");

            System.out.println(segment.get(ValueLayout.JAVA_FLOAT, 0));
            System.out.println(segment.get(ValueLayout.JAVA_FLOAT, 4));
            System.out.println(segment.get(ValueLayout.JAVA_FLOAT, 8));

            System.out.println("Allocated Memory: 256 MB");
            System.out.println("Memory allocated successfully!");
        }
    }
}
