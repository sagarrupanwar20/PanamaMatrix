package com.panamamatrix;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

public class NativeMemoryBinding {

    public static void main(String[] args) throws Throwable {

        try (Arena arena = Arena.ofConfined()) {

            long size = 1024;

            MemorySegment segment = arena.allocate(size);

            Linker linker = Linker.nativeLinker();

            SymbolLookup library =
                    SymbolLookup.libraryLookup("msvcrt.dll", arena);

            var symbol = library.find("memset")
                    .orElseThrow(() ->
                            new UnsatisfiedLinkError("memset function not found"));

            MethodHandle memsetFunction = linker.downcallHandle(
                    symbol,
                    FunctionDescriptor.of(
                            ValueLayout.ADDRESS,
                            ValueLayout.ADDRESS,
                            ValueLayout.JAVA_INT,
                            ValueLayout.JAVA_LONG
                    )
            );

            MemorySegment nativeResult = (MemorySegment)
                    memsetFunction.invokeExact(segment, 65, size);

            System.out.println("Native C Memory Binding");
            System.out.println("Library: msvcrt.dll");
            System.out.println("Function: memset()");
            System.out.println("Allocated Off-Heap Memory: " + size + " bytes");
            System.out.println("Native Function Returned Address: "
                    + (nativeResult.address() == segment.address()));

            System.out.println("First Byte: "
                    + segment.get(ValueLayout.JAVA_BYTE, 0));

            System.out.println("Last Byte: "
                    + segment.get(ValueLayout.JAVA_BYTE, size - 1));

            System.out.println("Native Memory Operation Successful!");
        }
    }
}