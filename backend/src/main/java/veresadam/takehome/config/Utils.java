package veresadam.takehome.config;

/**
 * Collection of static utility methods.
 */
public final class Utils {
	private Utils() {}

	/**
	 * Strips a non-null String object of surronding whitespaces. Returns null if the parameter String is null, is empty, or contains only whitespaces.
	 */
	public static final String nullSafeStrip(String text) {
		var ret = text == null
			? null
			: text.strip();
		if (ret != null && ret.isBlank()) {
			return null;
		}
		return ret;
	}
}
