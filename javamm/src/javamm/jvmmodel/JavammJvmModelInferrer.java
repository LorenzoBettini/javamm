package javamm.jvmmodel;

import java.util.Arrays;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.common.types.JvmDeclaredType;
import org.eclipse.xtext.common.types.JvmOperation;
import org.eclipse.xtext.naming.IQualifiedNameProvider;
import org.eclipse.xtext.xbase.XBlockExpression;
import org.eclipse.xtext.xbase.jvmmodel.AbstractModelInferrer;
import org.eclipse.xtext.xbase.jvmmodel.IJvmDeclaredTypeAcceptor;
import org.eclipse.xtext.xbase.jvmmodel.JvmTypesBuilder;
import org.eclipse.xtext.xbase.lib.Procedures.Procedure1;

import com.google.inject.Inject;

import javamm.javamm.JavammMethod;
import javamm.javamm.JavammProgram;

/**
 * <p>Infers a JVM model from the source model.</p>
 *
 * <p>The JVM model should contain all elements that would appear in the Java code
 * which is generated from the source model. Other models link against the JVM model rather than the source model.</p>
 */
public class JavammJvmModelInferrer extends AbstractModelInferrer {

	/**
	 * Convenience API to build and initialize JVM types and their members.
	 */
	@Inject
	private JvmTypesBuilder typesBuilder;

	@Inject
	private IQualifiedNameProvider qualifiedNameProvider;

	/**
	 * Infers JVM types for each supported model element in a resource.
	 *
	 * @param element the model to create one or more {@link JvmDeclaredType declared types} from
	 * @param acceptor attaches each created top-level type to the current resource.
	 *     {@link IJvmDeclaredTypeAcceptor#accept(JvmDeclaredType, Procedure1)} accepts the empty type
	 *     during pre-indexing and initializes it with the supplied callback during indexing.
	 * @param isPreIndexingPhase whether the global index is still being built.
	 *     During this phase, inference must avoid linking through the index.
	 */
	@Override
	public void infer(EObject element, IJvmDeclaredTypeAcceptor acceptor, boolean isPreIndexingPhase) {
		if (element instanceof JavammProgram program) {
			inferProgram(program, acceptor, isPreIndexingPhase);
		} else if (element != null) {
			super.infer(element, acceptor, isPreIndexingPhase);
		} else {
			throw new IllegalArgumentException("Unhandled parameter types: "
				+ Arrays.asList(element, acceptor, isPreIndexingPhase));
		}
	}

	protected void inferProgram(JavammProgram program, IJvmDeclaredTypeAcceptor acceptor, boolean isPreIndexingPhase) {
		var main = program.getMain();
		var className = qualifiedNameProvider.getFullyQualifiedName(program);
		acceptor.accept(typesBuilder.toClass(program, className), type -> {
			for (var method : program.getJavammMethods()) {
				typesBuilder.operator_add(type.getMembers(), toJvmMethod(method));
			}

			// to make org.eclipse.xtext.xbase.imports.TypeUsageCollector.collectAllReferences(EObject) find
			// all used type references and thus to make OrganizeImports work, we must associate the Java main
			// method to the Main model element.
			// the class gets one main method
			typesBuilder.operator_add(type.getMembers(), toMainMethod(main));
		});
	}

	private JvmOperation toJvmMethod(JavammMethod method) {
		return typesBuilder.toMethod(method, method.getName(), method.getType(), operation -> {
			typesBuilder.setDocumentation(operation, typesBuilder.getDocumentation(method));
			operation.setStatic(true);
			for (var parameter : method.getParams()) {
				var parameterType = parameter.getParameterType();
				if (parameter.isVarArgs()) {
					// varArgs is a property of JvmExecutable
					operation.setVarArgs(true);
					parameterType = typesBuilder.addArrayTypeDimension(parameterType);
				}
				typesBuilder.operator_add(operation.getParameters(),
					typesBuilder.toParameter(parameter, parameter.getName(), parameterType));
			}
			typesBuilder.setBody(operation, method.getBody());
		});
	}

	private JvmOperation toMainMethod(XBlockExpression main) {
		return typesBuilder.toMethod(main, "main", _typeReferenceBuilder.typeRef(void.class), operation -> {
			var argsType = typesBuilder.addArrayTypeDimension(_typeReferenceBuilder.typeRef(String.class));
			operation.getParameters().add(typesBuilder.toParameter(main, "args", argsType));
			operation.setStatic(true);
			// Associate the script as the body of the main method
			typesBuilder.setBody(operation, main);
		});
	}
}
