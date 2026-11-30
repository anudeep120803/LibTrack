
package com.libtrack.backend.dto.response;

public record InventoryResponse(

        Long bookId,
        String bookTitle,
        long totalCopies,
        long availableCopies,
        long borrowedCopies,
        long maintenanceCopies,
        long lostCopies

) {
}
