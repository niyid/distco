package jakarta.persistence;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
public @interface Basic { FetchType fetch() default FetchType.EAGER; }
