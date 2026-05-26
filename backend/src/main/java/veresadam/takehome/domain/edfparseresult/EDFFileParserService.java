package veresadam.takehome.domain.edfparseresult;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import veresadam.takehome.config.Utils;
import veresadam.takehome.edflib.EDFException;
import veresadam.takehome.edflib.EDFreader;

@Service
@Slf4j
public class EDFFileParserService {

	@Getter
	List<EDFFileData> results = Collections.synchronizedList(new ArrayList<>());

	/**
	 * Returns a {@link LocalDateTime} built from the date and time components of the edf header
	 * Returns null if either value is less than 0 (inconsistent), or LocalDateTime.of throws DateTimeException
	 */
	private LocalDateTime getReaderStartDateTime(EDFreader reader) {
		List<Integer> values = List.of(
			reader.getStartDateYear(), reader.getStartDateMonth(), reader.getStartDateDay(),
			reader.getStartTimeHour(), reader.getStartTimeMinute(), reader.getStartTimeSecond()
		);
		if (values.stream().anyMatch(v -> v < 0)) {
			return null;
		}
		try {
			return LocalDateTime.of(
				values.get(0), values.get(1), values.get(2),
				values.get(3), values.get(4), values.get(5)
			);
		} catch (DateTimeException e) {
			return null;
		}
	}

	/**
	 * Returns the channel name or null if channel id doesn't exist
	 */
	private String getReaderSignalLabel(EDFreader reader, int signalIdx) {
		try {
			return reader.getSignalLabel(signalIdx);
		} catch (EDFException e) {
			return null;
		}
	}

	/**
	 * Returns the channel type or null if channel id doesn't exist
	 */
	private String getReaderTransducer(EDFreader reader, int signalIdx) {
		try {
			return reader.getTransducer(signalIdx);
		} catch (EDFException e) {
			return null;
		}
	}

	public void parse(Path path) {
		String pathStr = path.toString();
		String fileName = path.getFileName().toString();

		try (var reader = new EDFreader(pathStr)) {
			var patientCode = Utils.nullSafeStrip(reader.getPatientCode());
			var patientName = Utils.nullSafeStrip(reader.getPatientName());
			var startDateTime = getReaderStartDateTime(reader);
			var durationSec = new BigDecimal(reader.getFileDuration())
				.divide(BigDecimal.ONE.scaleByPowerOfTen(7)) //10^2 (100 nanoseconds per edf time unit) / 10^9 (seconds to nano conversion) = 10^-7
				.setScale(4, RoundingMode.HALF_UP);
			var annotations = reader.annotationslist.size();
			var signals = reader.getNumSignals();
			var signalData = IntStream.range(0, signals).boxed()
				.map(i -> new EDFFileSignalData(
					Utils.nullSafeStrip(getReaderSignalLabel(reader, i)),
					Utils.nullSafeStrip(getReaderTransducer(reader, i))))
				.toList();

			results.add(new EDFFileData(
				fileName, patientCode, patientName,
				startDateTime, durationSec, annotations,
				signals, signalData
			));
		} catch (IOException e) {
			results.add(new EDFCorruptedFileData(fileName, "Couldn't read file: " + e.getMessage()));
			log.warn("IOException - Couldn't read file at: {}. Error: {}", pathStr, e.getMessage());
		} catch (EDFException e) {
			results.add(new EDFCorruptedFileData(fileName, "Parse error: " + e.getMessage()));
			log.warn("EDFException - Couldn't parse file at: {}. Error: {}", pathStr, e.getMessage());
		} catch (Exception e) {
			results.add(new EDFCorruptedFileData(fileName, "Generic error: " + e.getMessage()));
			log.warn("Exception - Generic exception for file at: {}. Error: {}", pathStr, e.getMessage());
		}
	}
}
