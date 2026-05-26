# Design principles

The purpose of this markdown document is to answer fixed questions made for this assignment in a possibly not-so-fixed format.
The required questions are included in italics before each paragraph.

## Assumptions

*What assumptions did you make about the EDF files?*

I made the following assumptions:
- EDF files are physically located on the same device as the server application
- EDF files may not have a proper .edf extension. All files are parsed under `app.edf-path`, regardless of being obviously of improper extension (.pdf, .txt etc.).
- A rough assumption was made that the parser could hit loads as heavy as hundreds or even thousands of files.

*What parts of the requirements were unclear or underspecified?*

- EDF as a file format is probably widely unknown. This task required me to both learn some of how the EDF headers are built and I also needed to research the different third-party parsers to work with.
- It was stated that EDF files may be *"missing important metadata"* or be *"internally inconsistent"* without giving any hints as to what *important metadata* or *inconsistency* may mean in practice.
- The EDF specs do not state any field called *Identifier* as expected from the backend extraction specification.

*How did you resolve those ambiguities?*

- I defined *Important metadata* as any field or channels listed as expected. A parse was considered *incomplete* if any expected field was missing.
- For *Internal inconsistency*, I handled one such case: when the recording time would contain inconsistent (less than 0) numbers in either part of its `YYYY-MM-DDTHH:MM:SS` format.
- I recognize that the required EDF header *Identifier* was probably deliberately named that way, so I'd have to think of some identifier. I went with *Patient code* as the ID.

## Decisions

*Which technical decisions had multiple valid options?*

- From the perspective of parallelization, the more modern Java 21 virtual thread API could be used. VTs would introduce performance gains past thousands of file reads. One main tradeoff would be problematic exception handling with the executor lambdas.
- Reading the files sequentially, without parallelization would be also fine until parsing hits files in the hundreds.
- There are quite a few third-party EDF parser libs out there.
- File scanning could be single-level or could also go through subdirs.
- Displaying data on the front-end, especially errors could go separate ways. Errors could be shown as tooltips on incomplete/corrupted rows. I chose to implement a tree table with file data as root nodes and errors/channels as children. Errors are listed one-by-one (missing data, parse error etc.).
- Parse statuses could have been displayed as differently colored rows.

*Why did you choose the approach you implemented?*

- I went with `parallelStream()` for parsing the files in parallel, because it's a simple solution and greatly enhances performance in case of a lot of files.
- For parsing, I chose [EDFlib-Java](https://gitlab.com/Teuniz/EDFlib-Java) as it was a purely source based solution, and was small and easy enough to comprehend. I had to modify the source to make EDFreader implement Closeable, to automatically close the RandomAccessFile stream in a Java try.
- File scanning happens only in the app parameter directory. It doesn't follow subfolders.
- Tree table on UI with errors and channels as children per row helps display data in proper groups.
- The UI parse status badges help differentiate rows in a less inclusive way than e.g. highlighting corrupted rows.

*What tradeoffs did you consciously accept?*

- I don't really understand what the third-party parser fully does: I did not have the time to really research the codebase.
- Since using databases was prohibited and the specs clearly say to read all files in the directory, for a lot of files the RAM footprint will be noticeable.
- A side effect of the third-party EDF parser is that EDF(+) and BDF(+) formats can also be parsed. No test data was provided for the latter, so this wasn't verified properly.

## Simplifications

*What did you deliberately simplify or ignore?*

- Since the complete format of EDFs is unknown to me and I could not find a way to manually create these files for testing, the project only has the provided EDFs to test manually. Parse tests were not written for this reason. A few simple status (parsed, incomplete) evaluation tests were made.
- No size limit on files.
- I did not research what inconsistent states could mean for EDFs. The only one I added was handling inconsistent recording time parts.
- If the front-end app is refreshed in the browser while the back-end is still parsing, the user sees an incomplete state of the list. User has to refresh when parsing is done.

*Why was that acceptable for this assignment?*

- Mostly because of time limits and because the intention of this assignment is to assert technical and reasoning skills and not to be feature perfect.

## Reflection
*What is the weakest or most fragile part of your solution?*

- One problematic part is parsing as it's a not fully understood third-party lib.
- Exception handling and error message display is one other sensitive part.
- Since all files in a directory are parsed, one directory full of junk files could flood the RAM
- No pagination on UI. Could save some of the RAM with it.

*If this were production code, what would you change or improve first?*

- I would definitely add a database layer to persist the parse data.
- Populate the results list at once, after all files are parsed. This is to ensure that results are listed on the UI at once and not in bits.
- Start a polling job on the front-end, that sends requests every N seconds to the back-end checking if the parse job is done. If it's done, it would follow up with a call to get the results. This would resolve the problem of premature front-end reloading showing inconsistent lists.
- Would definitely add parse tests before deploying to prod.
- If a database should not be connected, I would not try to parse all files on startup, instead I would create an "in-memory" pagination solution: on startup, read only the first N files and handle returning other pages from the @Controller endpoint. Each page read would start parsing the needed files and drop the previous page's parsed files from the cache.
- Support for OpenAPI (swagger) docs, open /apidocs endpoint -> add API generation to the front-end build process to synchronize API request and response bodies
- Dockerized environment, with real env configs instead of e.g. fixed proxies to get around CORS
- Right now the parse results are dependend on the back-end server running. If it shuts down, the results are also lost. For heavier parse loads this is bad. I would consider adding a distributed RAM cache, like Redis. Then parsing would be separated from the server as a new job. The server's only purpose would be fetching data from the cache and sending the results to the front-end. Containerization would also support this idea a lot (redis cache envvar, number of workers can be set etc.).

*Which part of the solution are you most confident about, and why?*

- Parse status evaluation is simple and efficient. Doesn't try to handle more than what data it gets in its object.
- Parallelized parsing is also standardized and simple
- API endpoints are simple, `/api/statuses` is a bonus endpoint enhancing UX on the front-end, which only lists statuses available in the parse job results.
- UI is compact and easily understandable, in my opinion. The color-coded status badges make distinguishing each row easier. I added a nice skeleton body to the tree table, provided by PrimeVue in case the async fetches would take longer than usual. I made the filters handle min-max fields, not just exact matches for numeric and date columns.
