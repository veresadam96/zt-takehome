package veresadam.takehome.domain.edfparseresult;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Generic class representing a file parse result. Contains relevant data from the parsed EDF(+)/BDF(+) file.
 * Also contains the parsed file name and parse errors.
 * Failed (corrupted) parses use {@link EDFCorruptedFileData} instead.
 */
@Getter
@NoArgsConstructor
public class EDFFileData {
	protected String fileName;
	protected EDFFileParseStatus status;
	protected String patientCode;
	protected String patientName;
	protected LocalDateTime startDateTime;
	protected BigDecimal durationSec;
	protected int annotations;
	protected int signals;
	protected List<EDFFileSignalData> signalData;
	protected List<String> errors;

	public EDFFileData(
		String fileName,
		String patientCode,
		String patientName,
		LocalDateTime startDateTime,
		BigDecimal durationSec,
		int annotations,
		int signals,
		List<EDFFileSignalData> signalData
	) {
		this.fileName = fileName;
		this.patientCode = patientCode;
		this.patientName = patientName;
		this.startDateTime = startDateTime;
		this.durationSec = durationSec;
		this.annotations = annotations;
		this.signals = signals;
		this.signalData = signalData;
		this.status = evaluateStatus();
	}

	/**
	 * <pre>
	 * Sets the status for this file parse instance.
	 * Evaluates to either {@link EDFFileParseStatus.PARSED} if the file was completely parsed with all relevant data loaded,
	 * and evaluates to {@link EDFFileParseStatus.INCOMPLETE} if any data was missing.
	 * Misses handled:
	 * - Identifier
	 * - Patient name
	 * - Recording time
	 * - Recording length
	 * - Channel names and types
	 * </pre>
	 */
	private EDFFileParseStatus evaluateStatus() {
		boolean patientCodeOk = patientCode != null && !patientCode.isBlank();
		boolean patientNameOk = patientName != null && !patientName.isBlank();
		boolean startDateTimeOk = startDateTime != null;
		boolean durationSecOk = durationSec != null && durationSec.compareTo(BigDecimal.ZERO) > 0;

		boolean mainDataOk =
			patientCodeOk
			&& patientNameOk
			&& startDateTimeOk
			&& durationSecOk;

		List<String> missingChannelNames = IntStream.range(0, signalData.size()).boxed()
			.filter(i -> signalData.get(i).getName() == null || signalData.get(i).getName().isBlank())
			.map(i -> "Missing channel " + i + " name")
			.toList();
		List<String> missingChannelTypes = IntStream.range(0, signalData.size()).boxed()
			.filter(i -> signalData.get(i).getType() == null || signalData.get(i).getType().isBlank())
			.map(i -> "Missing channel " + i + " type")
			.toList();

		boolean signalDataOk =
			!signalData.isEmpty()
			&& missingChannelNames.isEmpty()
			&& missingChannelTypes.isEmpty();
		
		if (mainDataOk && signalDataOk) {
			return EDFFileParseStatus.PARSED;
		} else {
			var tmpErrors = new ArrayList<String>();
			if (!patientCodeOk) tmpErrors.add("Missing identifier");
			if (!patientNameOk) tmpErrors.add("Missing patient name");
			if (!startDateTimeOk) tmpErrors.add("Missing recording date");
			if (!durationSecOk) tmpErrors.add("Missing recording length");
			if (signalData.isEmpty()) {
				tmpErrors.add("Missing channels");
			} else {
				tmpErrors.addAll(missingChannelNames);
				tmpErrors.addAll(missingChannelTypes);
			}
			errors = Collections.unmodifiableList(tmpErrors);
			return EDFFileParseStatus.INCOMPLETE;
		}

	}
}
