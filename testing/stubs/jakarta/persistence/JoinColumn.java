package jakarta.persistence;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
public @interface JoinColumn { String name() default ""; String referencedColumnName() default ""; boolean insertable() default true; boolean updatable() default true; }
