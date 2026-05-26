package veresadam.takehome.domain.edfparseresult;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class EDFFileDataTest {

	private static EDFFileData buildData(
		String patientCode,
		List<EDFFileSignalData> signalData
	) {
		return new EDFFileData(
			"file.file",
			patientCode,
			"abcd",
			LocalDateTime.now(),
			new BigDecimal("123.123"),
			0,
			signalData.size(),
			signalData
		);
	}

	/**
	 * Tests the result of a successful parse. Status should be PARSED, errors should be empty.
	 */
	@Test
	void testParsed() {
		EDFFileData data = buildData(
			"007",
			List.of(new EDFFileSignalData("bleble", "blublu"))
		);

		assertEquals(data.getStatus(), EDFFileParseStatus.PARSED);
		assertEquals(data.getErrors() == null, true);
	}

	/**
	 * Tests the result of an incomplete parse, with missing main data. Status should be INCOMPLETE, errors should contain missing code.
	 */
	@Test
	void testIncompleteMainData() {
		EDFFileData data = buildData(
			null,
			List.of(new EDFFileSignalData("abcd", "efgh"))
		);

		assertEquals(data.getStatus(), EDFFileParseStatus.INCOMPLETE);
		assertEquals(data.getErrors().contains("Missing identifier"), true);
	}

	/**
	 * Tests the result of an incomplete parse, with missing channel data. Status should be INCOMPLETE, errors should contain missing channel.
	 */
	@Test
	void testIncompleteChannelData() {
		EDFFileData data = buildData(
			"6k4ko3mm",
			List.of(new EDFFileSignalData(null, "asd"))
		);

		assertEquals(data.getStatus(), EDFFileParseStatus.INCOMPLETE);
		assertEquals(data.getErrors().contains("Missing channel 0 name"), true);
	}
}
