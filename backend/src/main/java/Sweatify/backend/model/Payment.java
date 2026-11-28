package Sweatify.backend.model;

import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import Sweatify.backend.model.enums.PaymentMethod;
import Sweatify.backend.model.enums.PaymentStatus;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "payments")
public class Payment {

    @Id
    private ObjectId id;

    @org.springframework.data.mongodb.core.index.Indexed(unique = true, name = "uq_payment_booking")
    private ObjectId bookingId;
    private Sweatify.backend.model.enums.PaymentMethod method;

    @org.springframework.data.mongodb.core.mapping.Field(targetType = org.springframework.data.mongodb.core.mapping.FieldType.DECIMAL128)
    private java.math.BigDecimal amount;

    private Sweatify.backend.model.enums.PaymentStatus status;
    private String referenceCode;
    private Instant paidAt;

    @org.springframework.data.annotation.CreatedDate
    private Instant createdAt;

    @org.springframework.data.annotation.LastModifiedDate
    private Instant updatedAt;

}
