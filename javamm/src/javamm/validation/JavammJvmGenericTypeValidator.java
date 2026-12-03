package javamm.validation;

import java.util.List;
import java.util.Set;
import java.util.function.Function;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.common.types.JvmGenericType;
import org.eclipse.xtext.xbase.jvmmodel.IJvmModelAssociations;
import org.eclipse.xtext.xbase.typesystem.override.IResolvedExecutable;
import org.eclipse.xtext.xbase.validation.JvmGenericTypeValidator;

import com.google.inject.Inject;

import javamm.javamm.JavammMethod;
import javamm.javamm.JavammPackage;
import javamm.javamm.Main;

public class JavammJvmGenericTypeValidator extends JvmGenericTypeValidator {
	private static final String MAIN_SIGNATURE = "main(java.lang.String[])";

	@Inject
	private IJvmModelAssociations associations;

	@Override
	protected <E extends IResolvedExecutable> void checkDuplicateExecutables(
			final JvmGenericType type, final List<E> executables,
			final Function<String, List<E>> bySignature, final Set<EObject> flagged) {
		var mainMethods = bySignature.apply(MAIN_SIGNATURE);
		if (mainMethods.stream().map(it -> associations.getPrimarySourceElement(it.getDeclaration()))
				.noneMatch(Main.class::isInstance)) {
			super.checkDuplicateExecutables(type, executables, bySignature, flagged);
			return;
		}

		// The generated entry point has no source name to highlight.
		for (var executable : mainMethods) {
			var source = associations.getPrimarySourceElement(executable.getDeclaration());
			if (source instanceof JavammMethod) {
				flagged.add(source);
				error(MAIN_SIGNATURE + " is a reserved method", source,
					JavammPackage.Literals.JAVAMM_METHOD__NAME, JavammValidator.DUPLICATE_METHOD);
			}
		}
		super.checkDuplicateExecutables(type, executables,
			signature -> MAIN_SIGNATURE.equals(signature) ? List.of() : bySignature.apply(signature),
			flagged);
	}
}
