package jakarta.persistence;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
public @interface Inheritance { InheritanceType strategy() default InheritanceType.SINGLE_TABLE; }
