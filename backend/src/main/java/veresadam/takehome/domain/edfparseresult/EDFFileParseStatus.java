package veresadam.takehome.domain.edfparseresult;

import lombok.Getter;

/**
 * <pre>
 * Represents the parse statuses.
 * PARSED: Completely parsed without missing data or errors.
 * INCOMPLETE: Parsed with missing data.
 * CORRUPTED: Unable to parse due to errors. (IO, EDF parse etc.)
 * </pre>
 */
@Getter
public enum EDFFileParseStatus {
	PARSED("Parsed"),
	INCOMPLETE("Incomplete"),
	CORRUPTED("Corrupted")
	;

	private final String value;

	private EDFFileParseStatus(String value) {
		this.value = value;
	}
}
