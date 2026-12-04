package jakarta.persistence;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
public @interface Column { String name() default ""; String columnDefinition() default ""; int length() default 255; boolean nullable() default true; }
