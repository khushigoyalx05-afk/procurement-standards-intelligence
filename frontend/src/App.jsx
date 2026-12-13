import { useEffect, useMemo, useState } from "react";
import "./App.css";

const API_BASE = "http://localhost:8080";
const HISTORY_KEY = "standards-intelligence-analysis-history";

function App() {
  const [activeNav, setActiveNav] = useState("New Analysis");
  const [inputMode, setInputMode] = useState("pdf");

  const [file, setFile] = useState(null);
  const [documentText, setDocumentText] = useState("");

  const [results, setResults] = useState([]);
  const [selectedIndex, setSelectedIndex] = useState(0);

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  // =========================================================
  // HISTORY STATE
  // =========================================================

  const [history, setHistory] = useState([]);

  // =========================================================
  // STANDARDS LIBRARY STATE
  // =========================================================

  const [standards, setStandards] = useState([]);
  const [standardsLoading, setStandardsLoading] = useState(false);
  const [standardsError, setStandardsError] = useState("");
  const [standardSearch, setStandardSearch] = useState("");
  const [showAddStandard, setShowAddStandard] = useState(false);
  const [addStandardLoading, setAddStandardLoading] = useState(false);
  const [addStandardMessage, setAddStandardMessage] = useState("");

  // =========================================================
  // RELATIONSHIPS STATE
  // =========================================================

  const [relationships, setRelationships] = useState([]);
  const [relationshipsLoading, setRelationshipsLoading] =
    useState(false);
  const [relationshipsError, setRelationshipsError] =
    useState("");

  // =========================================================
  // NEW STANDARD
  // =========================================================

  const [newStandard, setNewStandard] = useState({
    isNumber: "",
    title: "",
    scope: "",
    edition: "",
    revision: "",
    status: "CURRENT",
    sector: "",
    source: "BIS LIMS",
    sourceUrl: "",
    hasAmendments: false,
    latestAmendment: "",
    statusEvidence: "",
  });

  // =========================================================
  // LOAD HISTORY
  // =========================================================

  useEffect(() => {
    try {
      const storedHistory =
        localStorage.getItem(HISTORY_KEY);

      if (!storedHistory) {
        return;
      }

      const parsedHistory =
        JSON.parse(storedHistory);

      if (Array.isArray(parsedHistory)) {
        setHistory(parsedHistory);
      }
    } catch (err) {
      console.error(
        "Failed to load analysis history:",
        err
      );
    }
  }, []);

  // =========================================================
  // SAVE HISTORY
  // =========================================================

  const saveHistory = ({
    type,
    title,
    input,
    results: analysisResults,
  }) => {
    if (
      !Array.isArray(analysisResults) ||
      analysisResults.length === 0
    ) {
      return;
    }

    const historyItem = {
      id: `${Date.now()}-${Math.random()
        .toString(36)
        .slice(2)}`,
      createdAt: new Date().toISOString(),
      type,
      title,
      input,
      results: analysisResults,
    };

    setHistory((previous) => {
      const updated = [
        historyItem,
        ...previous,
      ].slice(0, 50);

      try {
        localStorage.setItem(
          HISTORY_KEY,
          JSON.stringify(updated)
        );
      } catch (err) {
        console.error(
          "Failed to save analysis history:",
          err
        );
      }

      return updated;
    });
  };

  // =========================================================
  // DELETE HISTORY ITEM
  // =========================================================

  const deleteHistoryItem = (id) => {
    setHistory((previous) => {
      const updated = previous.filter(
        (item) => item.id !== id
      );

      try {
        localStorage.setItem(
          HISTORY_KEY,
          JSON.stringify(updated)
        );
      } catch (err) {
        console.error(
          "Failed to update analysis history:",
          err
        );
      }

      return updated;
    });
  };

  // =========================================================
  // CLEAR HISTORY
  // =========================================================

  const clearHistory = () => {
    setHistory([]);

    try {
      localStorage.removeItem(HISTORY_KEY);
    } catch (err) {
      console.error(
        "Failed to clear analysis history:",
        err
      );
    }
  };

  // =========================================================
  // OPEN HISTORY ITEM
  // =========================================================

  const openHistoryItem = (item) => {
    if (!item) {
      return;
    }

    setResults(
      Array.isArray(item.results)
        ? item.results
        : []
    );

    setSelectedIndex(0);
    setError("");

    if (item.type === "PDF") {
      setInputMode("pdf");
      setFile(null);
      setDocumentText("");
    } else {
      setInputMode("text");
      setFile(null);
      setDocumentText(
        item.input || ""
      );
    }

    setActiveNav("New Analysis");
  };

  // =========================================================
  // SELECTED RESULT
  // =========================================================

  const selectedStandard =
    results.length > 0
      ? results[selectedIndex]
      : null;

  // =========================================================
  // RESULT COUNTS
  // =========================================================

  const counts = useMemo(
  () => ({
    analyzed: results.length,

    recommended: results.filter(
      (r) =>
        getRecommendationCategory(r) ===
        "RECOMMENDED"
    ).length,

    potential: results.filter(
      (r) =>
        getRecommendationCategory(r) ===
        "POTENTIAL"
    ).length,

    insufficient: results.filter(
      (r) =>
        getRecommendationCategory(r) ===
        "INSUFFICIENT_EVIDENCE"
    ).length,
  }),
  [results]
);
  // =========================================================
  // FILTERED STANDARDS
  // =========================================================

  const filteredStandards = useMemo(() => {
    const query =
      standardSearch.trim().toLowerCase();

    if (!query) {
      return standards;
    }

    return standards.filter(
      (standard) =>
        [
          standard.isNumber,
          standard.title,
          standard.scope,
          standard.sector,
          standard.status,
          standard.edition,
        ]
          .filter(Boolean)
          .some((value) =>
            String(value)
              .toLowerCase()
              .includes(query)
          )
    );
  }, [standards, standardSearch]);

  // =========================================================
  // FILE HANDLING
  // =========================================================

  const handleFileChange = (event) => {
    const selectedFile =
      event.target.files?.[0];

    if (!selectedFile) {
      return;
    }

    setFile(selectedFile);
    setError("");
    setResults([]);
    setSelectedIndex(0);
  };

  const removeFile = () => {
    setFile(null);
    setResults([]);
    setSelectedIndex(0);
    setError("");
  };

  // =========================================================
  // PDF ANALYSIS
  // =========================================================

  const analyzePdf = async () => {
    if (!file) {
      setError(
        "Please select a PDF procurement document."
      );
      return;
    }

    if (
      file.type !== "application/pdf"
    ) {
      setError(
        "Only PDF files are supported."
      );
      return;
    }

    const formData = new FormData();

    formData.append("file", file);

    setLoading(true);
    setError("");
    setResults([]);
    setSelectedIndex(0);

    try {
      const response = await fetch(
        `${API_BASE}/api/standards/procurement-recommend-pdf`,
        {
          method: "POST",
          body: formData,
        }
      );

      if (!response.ok) {
        throw new Error(
          (await response.text()) ||
            "Failed to analyze the PDF."
        );
      }

      const data =
        await response.json();

      const analysisResults =
        Array.isArray(data)
          ? data
          : [];

      setResults(analysisResults);

      if (analysisResults.length > 0) {
        saveHistory({
          type: "PDF",
          title: file.name,
          input: file.name,
          results: analysisResults,
        });
      }
    } catch (err) {
      setError(
        err.message ||
          "Something went wrong while analyzing the PDF."
      );
    } finally {
      setLoading(false);
    }
  };

  // =========================================================
  // TEXT ANALYSIS
  // =========================================================

  const analyzeText = async () => {
    if (!documentText.trim()) {
      setError(
        "Please enter a procurement specification."
      );
      return;
    }

    setLoading(true);
    setError("");
    setResults([]);
    setSelectedIndex(0);

    try {
      const response = await fetch(
        `${API_BASE}/api/standards/procurement-recommend-text`,
        {
          method: "POST",
          headers: {
            "Content-Type": "text/plain",
          },
          body: documentText,
        }
      );

      if (!response.ok) {
        throw new Error(
          (await response.text()) ||
            "Failed to analyze the specification."
        );
      }

      const data =
        await response.json();

      const analysisResults =
        Array.isArray(data)
          ? data
          : [];

      setResults(analysisResults);

      if (analysisResults.length > 0) {
        const firstLine =
          documentText
            .trim()
            .split(/\r?\n/)
            .find(
              (line) => line.trim()
            );

        saveHistory({
          type: "TEXT",
          title:
            firstLine ||
            "Procurement Specification",
          input: documentText,
          results: analysisResults,
        });
      }
    } catch (err) {
      setError(
        err.message ||
          "Something went wrong while analyzing the specification."
      );
    } finally {
      setLoading(false);
    }
  };

  // =========================================================
  // LOAD STANDARDS
  // =========================================================

  const loadStandards = async () => {
    setStandardsLoading(true);
    setStandardsError("");

    try {
      const response = await fetch(
        `${API_BASE}/api/standards`
      );

      if (!response.ok) {
        throw new Error(
          (await response.text()) ||
            "Failed to load standards."
        );
      }

      const data =
        await response.json();

      setStandards(
        Array.isArray(data)
          ? data
          : []
      );
    } catch (err) {
      setStandardsError(
        err.message ||
          "Something went wrong while loading standards."
      );
    } finally {
      setStandardsLoading(false);
    }
  };

  // =========================================================
  // OPEN STANDARDS
  // =========================================================

  const openStandards = () => {
    setActiveNav("Standards");
    setShowAddStandard(false);
    setAddStandardMessage("");
    setStandardSearch("");
    loadStandards();
  };

  // =========================================================
  // LOAD RELATIONSHIPS
  // =========================================================

  const loadRelationships = async () => {
    setRelationshipsLoading(true);
    setRelationshipsError("");

    try {
      const response = await fetch(
        `${API_BASE}/api/standards/relationships`
      );

      if (!response.ok) {
        throw new Error(
          (await response.text()) ||
            "Failed to load relationships."
        );
      }

      const data =
        await response.json();

      setRelationships(
        Array.isArray(data)
          ? data
          : []
      );
    } catch (err) {
      setRelationshipsError(
        err.message ||
          "Something went wrong while loading relationships."
      );
    } finally {
      setRelationshipsLoading(false);
    }
  };

  // =========================================================
  // OPEN RELATIONSHIPS
  // =========================================================

  const openRelationships = () => {
    setActiveNav("Relationships");
    loadRelationships();
  };

  // =========================================================
  // UPDATE NEW STANDARD
  // =========================================================

  const updateNewStandard = (
    field,
    value
  ) => {
    setNewStandard((previous) => ({
      ...previous,
      [field]: value,
    }));
  };

  // =========================================================
  // RESET NEW STANDARD
  // =========================================================

  const resetNewStandard = () => {
    setNewStandard({
      isNumber: "",
      title: "",
      scope: "",
      edition: "",
      revision: "",
      status: "CURRENT",
      sector: "",
      source: "BIS LIMS",
      sourceUrl: "",
      hasAmendments: false,
      latestAmendment: "",
      statusEvidence: "",
    });
  };

  // =========================================================
  // ADD STANDARD
  // =========================================================

  const addStandard = async (
    event
  ) => {
    event.preventDefault();

    setAddStandardMessage("");
    setStandardsError("");

    if (
      !newStandard.isNumber.trim()
    ) {
      setAddStandardMessage(
        "IS Number is required."
      );
      return;
    }

    if (!newStandard.title.trim()) {
      setAddStandardMessage(
        "Title is required."
      );
      return;
    }

    if (!newStandard.sector.trim()) {
      setAddStandardMessage(
        "Sector is required."
      );
      return;
    }

    setAddStandardLoading(true);

    const payload = {
      isNumber:
        newStandard.isNumber.trim(),

      title:
        newStandard.title.trim(),

      scope:
        newStandard.scope.trim() ||
        null,

      edition:
        newStandard.edition.trim() ||
        null,

      revision:
        newStandard.revision.trim() ||
        null,

      status:
        newStandard.status,

      sector:
        newStandard.sector.trim(),

      source:
        newStandard.source.trim() ||
        null,

      sourceUrl:
        newStandard.sourceUrl.trim() ||
        null,

      hasAmendments:
        newStandard.hasAmendments,

      latestAmendment:
        newStandard.latestAmendment.trim() ||
        null,

      statusEvidence:
        newStandard.statusEvidence.trim() ||
        null,
    };

    try {
      const response = await fetch(
        `${API_BASE}/api/standards`,
        {
          method: "POST",
          headers: {
            "Content-Type":
              "application/json",
          },
          body: JSON.stringify(
            payload
          ),
        }
      );

      if (!response.ok) {
        throw new Error(
          (await response.text()) ||
            "Failed to add the standard."
        );
      }

      const createdStandard =
        await response.json();

      setStandards((previous) => [
        createdStandard,
        ...previous,
      ]);

      setAddStandardMessage(
        "Standard added successfully."
      );

      resetNewStandard();
      setShowAddStandard(false);
    } catch (err) {
      setAddStandardMessage(
        err.message ||
          "Something went wrong while adding the standard."
      );
    } finally {
      setAddStandardLoading(false);
    }
  };

  // =========================================================
  // RESET ANALYSIS
  // =========================================================

  const resetAnalysis = () => {
    setFile(null);
    setDocumentText("");
    setResults([]);
    setSelectedIndex(0);
    setError("");
    setActiveNav("New Analysis");
  };

  // =========================================================
  // RENDER
  // =========================================================

  return (
    <div className="app">

      {/* =====================================================
          SIDEBAR
          ===================================================== */}

      <aside className="sidebar">

        <div className="brand">

          <div className="brand-mark">
            SI
          </div>

          <div>
            <strong>
              Standards Intelligence
            </strong>

            <span>
              Procurement Analysis
            </span>
          </div>

        </div>

        <div className="nav-group">

          <span className="nav-title">
            WORKSPACE
          </span>

          <NavButton
            active={
              activeNav === "New Analysis"
            }
            onClick={resetAnalysis}
            icon="+"
            text="New Analysis"
          />

          <NavButton
            active={
              activeNav === "History"
            }
            onClick={() =>
              setActiveNav("History")
            }
            icon="◷"
            text="History"
          />

        </div>

        <div className="nav-group">

          <span className="nav-title">
            KNOWLEDGE
          </span>

          <NavButton
            active={
              activeNav === "Standards"
            }
            onClick={openStandards}
            icon="≡"
            text="Standards"
          />

          <NavButton
            active={
              activeNav === "Relationships"
            }
            onClick={openRelationships}
            icon="↔"
            text="Relationships"
          />

        </div>

        <div className="sidebar-bottom">

          <NavButton
            active={
              activeNav === "Settings"
            }
            onClick={() =>
              setActiveNav("Settings")
            }
            icon="⚙"
            text="Settings"
          />

          <div className="system-status">

            <span className="online-dot" />

            <div>
              <strong>
                System Ready
              </strong>

              <span>
                AI engine connected
              </span>
            </div>

          </div>

        </div>

      </aside>

      {/* =====================================================
          MAIN
          ===================================================== */}

      <main className="main">

        {/* ===================================================
            TOPBAR
            =================================================== */}

        <header className="topbar">

          <div className="page-location">

            <span>
              Procurement Intelligence
            </span>

            <b>/</b>

            <strong>
              {activeNav}
            </strong>

          </div>

          <div className="topbar-status">

            <span>
              <i />
              AI Engine Online
            </span>

            <small>
              RAG
            </small>

          </div>

        </header>

        <div className="page">

          {/* =================================================
              NEW ANALYSIS
              ================================================= */}

          {activeNav === "New Analysis" ? (

            <>

              <section className="title-section">

                <div>

                  <span className="section-kicker">
                    PROCUREMENT STANDARDS ENGINE
                  </span>

                  <h1>
                    Identify Applicable Indian Standards
                  </h1>

                  <p>
                    Analyze procurement specifications
                    and retrieve relevant standards
                    with evidence-based recommendations.
                  </p>

                </div>

              </section>

              {/* INPUT PANEL */}

              <section className="input-panel">

                <div className="input-header">

                  <div>

                    <span className="step">
                      01
                    </span>

                    <div>

                      <h2>
                        Procurement Specification
                      </h2>

                      <p>
                        Upload a tender PDF or paste
                        the specification text.
                      </p>

                    </div>

                  </div>

                  <span className="formats">
                    PDF · TEXT
                  </span>

                </div>

                {/* TABS */}

                <div className="tabs">

                  <button
                    className={
                      inputMode === "pdf"
                        ? "tab active"
                        : "tab"
                    }
                    onClick={() => {
                      setInputMode("pdf");
                      setError("");
                    }}
                  >
                    Document
                  </button>

                  <button
                    className={
                      inputMode === "text"
                        ? "tab active"
                        : "tab"
                    }
                    onClick={() => {
                      setInputMode("text");
                      setError("");
                    }}
                  >
                    Specification Text
                  </button>

                </div>

                {/* PDF INPUT */}

                {inputMode === "pdf" ? (

                  <div className="input-content">

                    <label className="upload-area">

                      <input
                        type="file"
                        accept="application/pdf"
                        onChange={
                          handleFileChange
                        }
                      />

                      <div className="upload-icon">
                        ↑
                      </div>

                      <strong>
                        {file
                          ? file.name
                          : "Drop procurement PDF here"}
                      </strong>

                      <span>
                        {file
                          ? formatFileSize(
                              file.size
                            )
                          : "or click to browse"}
                      </span>

                    </label>

                    {file && (

                      <div className="selected-file">

                        <div>

                          <b>
                            PDF
                          </b>

                          <span>
                            {file.name}
                          </span>

                        </div>

                        <button
                          onClick={
                            removeFile
                          }
                        >
                          Remove
                        </button>

                      </div>

                    )}

                    <div className="input-footer">

                      <span>
                        PDF text will be extracted
                        automatically.
                      </span>

                      <button
                        className="primary-button"
                        disabled={
                          loading || !file
                        }
                        onClick={
                          analyzePdf
                        }
                      >

                        {loading ? (

                          <>
                            <Spinner />
                            Analyzing...
                          </>

                        ) : (

                          <>
                            Analyze Document
                            <b>→</b>
                          </>

                        )}

                      </button>

                    </div>

                  </div>

                ) : (

                  /* TEXT INPUT */

                  <div className="input-content">

                    <textarea
                      className="spec-text"
                      value={documentText}
                      onChange={(e) =>
                        setDocumentText(
                          e.target.value
                        )
                      }
                      placeholder={`Paste procurement requirements here...

Example:
LED-based street lighting equipment for outdoor road and public-area illumination. The enclosure shall be weather-resistant and provide protection against ingress of dust and water. Equipment shall satisfy applicable electrical safety requirements and meet applicable performance requirements.`}
                    />

                    <div className="text-footer">

                      <span>
                        {documentText.length} characters
                      </span>

                      <button
                        className="primary-button"
                        disabled={
                          loading ||
                          !documentText.trim()
                        }
                        onClick={
                          analyzeText
                        }
                      >

                        {loading ? (

                          <>
                            <Spinner />
                            Analyzing...
                          </>

                        ) : (

                          <>
                            Analyze Specification
                            <b>→</b>
                          </>

                        )}

                      </button>

                    </div>

                  </div>

                )}

                {error && (

                  <div className="error">

                    <b>!</b>

                    <span>
                      {error}
                    </span>

                  </div>

                )}

              </section>

              {/* RESULTS */}

              {results.length > 0 && (

                <section className="results-section">

                  <div className="results-top">

                    <div>

                      <span className="section-kicker">
                        02 · ANALYSIS RESULTS
                      </span>

                      <h2>
                        Standards Analysis
                      </h2>

                    </div>

                    <button
                      className="secondary-button"
                      onClick={
                        resetAnalysis
                      }
                    >
                      + New Analysis
                    </button>

                  </div>

                  {/* METRICS */}

                  <div className="metrics">

                    <Metric
                      label="Standards Analyzed"
                      value={
                        counts.analyzed
                      }
                    />

                    <Metric
                      label="Recommended"
                      value={
                        counts.recommended
                      }
                      className="green"
                    />

                    <Metric
                      label="Potential"
                      value={
                        counts.potential
                      }
                      className="amber"
                    />

                    <Metric
                      label="Needs Evidence"
                      value={
                        counts.insufficient
                      }
                      className="gray"
                    />

                  </div>

                  {/* RESULTS GRID */}

                  <div className="results-grid">

                    {/* RESULTS TABLE */}

                    <div className="table-panel">

                      <div className="panel-title">

                        <div>

                          <strong>
                            Standards
                          </strong>

                          <span>
                            {results.length} candidates
                          </span>

                        </div>

                        <small>
                          Ranked by retrieval relevance
                        </small>

                      </div>

                      <div className="table-head">

                        <span>
                          STANDARD
                        </span>

                        <span>
                          STATUS
                        </span>

                        <span>
                          COVERAGE
                        </span>

                        <span>
                          SCORE
                        </span>

                      </div>

                      {results.map(
                        (standard, index) => (

                          <button
                            key={
                              standard.isNumber
                            }
                            className={`table-row ${
                              index ===
                              selectedIndex
                                ? "selected"
                                : ""
                            }`}
                            onClick={() =>
                              setSelectedIndex(
                                index
                              )
                            }
                          >

                            <div className="standard-name">

                              <small>
                                {String(
                                  index + 1
                                ).padStart(
                                  2,
                                  "0"
                                )}
                              </small>

                              <div>

                                <strong>
                                  {
                                    standard.isNumber
                                  }
                                </strong>

                                <span>
                                  {
                                    standard.title
                                  }
                                </span>

                              </div>

                            </div>

                           
                            <Status status={getRecommendationCategory(standard)} />

                            <div className="coverage">

                              <strong>
                                {(
                                  standard.coverage *
                                  100
                                ).toFixed(1)}
                                %
                              </strong>

                              <div>
                                <i
                                  style={{
                                    width: `${Math.min(
                                      standard.coverage *
                                        100,
                                      100
                                    )}%`,
                                  }}
                                />
                              </div>

                            </div>

                            <div className="score">

                              <strong>
                                {standard.bestScore !==
                                undefined
                                  ? standard.bestScore.toFixed(
                                      3
                                    )
                                  : "—"}
                              </strong>

                              <span>
                                retrieval
                              </span>

                            </div>

                          </button>

                        )
                      )}

                    </div>

                    {/* DETAILS */}

                    {selectedStandard && (
                      <Details
                        standard={
                          selectedStandard
                        }
                      />
                    )}

                  </div>

                </section>

              )}

            </>

          ) : activeNav === "History" ? (

            <HistoryView
              history={history}
              onOpen={openHistoryItem}
              onDelete={deleteHistoryItem}
              onClear={clearHistory}
            />

          ) : activeNav === "Standards" ? (

            <StandardsLibrary
              standards={
                filteredStandards
              }
              totalStandards={
                standards.length
              }
              search={
                standardSearch
              }
              setSearch={
                setStandardSearch
              }
              loading={
                standardsLoading
              }
              error={
                standardsError
              }
              showAddStandard={
                showAddStandard
              }
              setShowAddStandard={
                setShowAddStandard
              }
              newStandard={
                newStandard
              }
              updateNewStandard={
                updateNewStandard
              }
              addStandard={
                addStandard
              }
              addStandardLoading={
                addStandardLoading
              }
              addStandardMessage={
                addStandardMessage
              }
              onRefresh={
                loadStandards
              }
            />

          ) : activeNav === "Relationships" ? (

            <RelationshipsView
              relationships={
                relationships
              }
              loading={
                relationshipsLoading
              }
              error={
                relationshipsError
              }
            />

          ) : activeNav === "Settings" ? (

            <SettingsView
              historyCount={
                history.length
              }
              onClearHistory={
                clearHistory
              }
            />

          ) : (

            <Placeholder
              title={activeNav}
              onBack={
                resetAnalysis
              }
            />

          )}

        </div>

      </main>

    </div>
  );
}

/* =========================================================
   HISTORY VIEW
   ========================================================= */

function HistoryView({
  history,
  onOpen,
  onDelete,
  onClear,
}) {
  return (
    <div className="history-page">

      <section className="title-section">

        <div>

          <span className="section-kicker">
            WORKSPACE
          </span>

          <h1>
            Analysis History
          </h1>

          <p>
            Review previous procurement analyses
            saved in this browser.
          </p>

        </div>

        {history.length > 0 && (

          <button
            className="secondary-button"
            onClick={() => {
              const confirmed =
                window.confirm(
                  "Clear all analysis history?"
                );

              if (confirmed) {
                onClear();
              }
            }}
          >
            Clear History
          </button>

        )}

      </section>

      {history.length === 0 ? (

        <div className="empty-state">

          <strong>
            No analysis history yet.
          </strong>

          <span>
            Completed analyses will appear here
            automatically.
          </span>

        </div>

      ) : (

        <section className="history-panel">

          <div className="panel-title">

            <div>

              <strong>
                Previous Analyses
              </strong>

              <span>
                {history.length} saved
              </span>

            </div>

            <small>
              Stored locally in this browser
            </small>

          </div>

          <div className="history-list">

            {history.map((item) => {

              const itemCounts =
                getResultCounts(
                  item.results
                );

              return (

                <article
                  className="history-card"
                  key={item.id}
                >

                  <div className="history-card-main">

                    <div className="history-card-top">

                      <span
                        className={`history-type ${
                          item.type === "PDF"
                            ? "pdf"
                            : "text"
                        }`}
                      >
                        {item.type}
                      </span>

                      <small>
                        {formatHistoryDate(
                          item.createdAt
                        )}
                      </small>

                    </div>

                    <h3>
                      {item.title ||
                        "Procurement Analysis"}
                    </h3>

                    <p>
                      {getHistoryPreview(
                        item.input
                      )}
                    </p>

                    <div className="history-counts">

                      <span>
                        {itemCounts.analyzed} analyzed
                      </span>

                      <span>
                        {itemCounts.potential} potential
                      </span>

                      <span>
                        {itemCounts.insufficient} needs evidence
                      </span>

                    </div>

                  </div>

                  <div className="history-card-actions">

                    <button
                      className="primary-button"
                      onClick={() =>
                        onOpen(item)
                      }
                    >
                      View Analysis
                      <b>→</b>
                    </button>

                    <button
                      className="history-delete-button"
                      onClick={() => {
                        const confirmed =
                          window.confirm(
                            "Delete this analysis from history?"
                          );

                        if (confirmed) {
                          onDelete(
                            item.id
                          );
                        }
                      }}
                    >
                      Delete
                    </button>

                  </div>

                </article>

              );
            })}

          </div>

        </section>

      )}

    </div>
  );
}

/* =========================================================
   SETTINGS VIEW
   ========================================================= */

function SettingsView({
  historyCount,
  onClearHistory,
}) {
  const handleClearHistory = () => {
    if (historyCount === 0) {
      return;
    }

    const confirmed =
      window.confirm(
        "Clear all saved analysis history?"
      );

    if (confirmed) {
      onClearHistory();
    }
  };

  return (
    <div className="settings-page">

      <section className="title-section">

        <div>

          <span className="section-kicker">
            SYSTEM CONFIGURATION
          </span>

          <h1>
            Settings
          </h1>

          <p>
            View the configuration and connected
            components of Standards Intelligence.
          </p>

        </div>

      </section>

      <div className="settings-grid">

        {/* APPLICATION */}

        <section className="settings-card">

          <div className="settings-card-header">

            <div>

              <span className="settings-icon">
                ◉
              </span>

              <div>

                <h2>
                  Application
                </h2>

                <p>
                  Core application configuration.
                </p>

              </div>

            </div>

          </div>

          <div className="settings-list">

            <SettingRow
              label="API Base URL"
              value={API_BASE}
              mono
            />

            <SettingRow
              label="Analysis Mode"
              value="Evidence-based RAG"
            />

            <SettingRow
              label="Input Formats"
              value="PDF · Text"
            />

            <SettingRow
              label="Application Version"
              value="SI Standards Intelligence v1.0"
            />

          </div>

        </section>

        {/* AI ENGINE */}

        <section className="settings-card">

          <div className="settings-card-header">

            <div>

              <span className="settings-icon">
                ✦
              </span>

              <div>

                <h2>
                  AI Engine
                </h2>

                <p>
                  Models and infrastructure used
                  for analysis.
                </p>

              </div>

            </div>

          </div>

          <div className="settings-list">

            <SettingRow
              label="LLM"
              value="Ollama · qwen3:4b"
            />

            <SettingRow
              label="Embedding Model"
              value="Ollama · mxbai-embed-large"
            />

            <SettingRow
              label="Vector Database"
              value="Qdrant"
            />

            <SettingRow
              label="Knowledge Graph"
              value="Neo4j"
            />

            <SettingRow
              label="Backend"
              value="Spring Boot + Spring AI"
            />

          </div>

        </section>

        {/* DATA */}

        <section className="settings-card">

          <div className="settings-card-header">

            <div>

              <span className="settings-icon">
                ▣
              </span>

              <div>

                <h2>
                  Data
                </h2>

                <p>
                  Local analysis history and
                  browser-stored data.
                </p>

              </div>

            </div>

          </div>

          <div className="settings-list">

            <SettingRow
              label="Saved Analyses"
              value={`${historyCount}`}
            />

            <div className="settings-action-row">

              <div>

                <strong>
                  Analysis History
                </strong>

                <span>
                  Remove all locally stored
                  analysis history.
                </span>

              </div>

              <button
                className="secondary-button"
                disabled={
                  historyCount === 0
                }
                onClick={
                  handleClearHistory
                }
              >
                Clear History
              </button>

            </div>

          </div>

        </section>

        {/* SYSTEM */}

        <section className="settings-card">

          <div className="settings-card-header">

            <div>

              <span className="settings-icon">
                ✓
              </span>

              <div>

                <h2>
                  System Status
                </h2>

                <p>
                  Current application connectivity.
                </p>

              </div>

            </div>

          </div>

          <div className="settings-list">

            <StatusSettingRow
              label="Backend"
              value="Connected"
            />

            <StatusSettingRow
              label="AI Engine"
              value="Connected"
            />

            <StatusSettingRow
              label="RAG Pipeline"
              value="Active"
            />

            <StatusSettingRow
              label="Knowledge Graph"
              value="Configured"
            />

          </div>

        </section>

      </div>

      <section className="settings-note">

        <span>
          SECURITY
        </span>

        <p>
          Model credentials, database credentials,
          API keys, vector-store configuration, and
          RAG parameters are intentionally kept in
          the backend configuration rather than exposed
          in the frontend.
        </p>

      </section>

    </div>
  );
}

/* =========================================================
   SETTING ROW
   ========================================================= */

function SettingRow({
  label,
  value,
  mono = false,
}) {
  return (
    <div className="setting-row">

      <span>
        {label}
      </span>

      <strong
        className={
          mono ? "mono" : ""
        }
      >
        {value}
      </strong>

    </div>
  );
}

/* =========================================================
   STATUS SETTING ROW
   ========================================================= */

function StatusSettingRow({
  label,
  value,
}) {
  return (
    <div className="setting-row">

      <span>
        {label}
      </span>

      <strong className="setting-status">

        <i />

        {value}

      </strong>

    </div>
  );
}

/* =========================================================
   STANDARDS LIBRARY
   ========================================================= */

function StandardsLibrary({
  standards,
  totalStandards,
  search,
  setSearch,
  loading,
  error,
  showAddStandard,
  setShowAddStandard,
  newStandard,
  updateNewStandard,
  addStandard,
  addStandardLoading,
  addStandardMessage,
  onRefresh,
}) {
  return (
    <div className="standards-page">

      <section className="title-section">

        <div>

          <span className="section-kicker">
            KNOWLEDGE BASE
          </span>

          <h1>
            Indian Standards Library
          </h1>

          <p>
            Maintain the standards knowledge base
            used by the recommendation engine.
          </p>

        </div>

        <button
          className="primary-button"
          onClick={() =>
            setShowAddStandard(
              !showAddStandard
            )
          }
        >
          {showAddStandard
            ? "Cancel"
            : "+ Add Standard"}
        </button>

      </section>

      {/* ADD STANDARD */}

      {showAddStandard && (

        <section className="input-panel">

          <div className="input-header">

            <div>

              <span className="step">
                01
              </span>

              <div>

                <h2>
                  Add Indian Standard
                </h2>

                <p>
                  Enter verified standard
                  information before adding
                  it to the knowledge base.
                </p>

              </div>

            </div>

            <span className="formats">
              STANDARD RECORD
            </span>

          </div>

          <form
            className="standard-form"
            onSubmit={
              addStandard
            }
          >

            <FormField
              label="IS Number"
              value={
                newStandard.isNumber
              }
              onChange={(value) =>
                updateNewStandard(
                  "isNumber",
                  value
                )
              }
              placeholder="IS 10322 (Part 1):2026"
            />

            <FormField
              label="Title"
              value={
                newStandard.title
              }
              onChange={(value) =>
                updateNewStandard(
                  "title",
                  value
                )
              }
              placeholder="Luminaires Part 1 General Requirements and Tests"
            />

            <FormField
              label="Scope"
              value={
                newStandard.scope
              }
              onChange={(value) =>
                updateNewStandard(
                  "scope",
                  value
                )
              }
              textarea
              placeholder="Describe the verified scope of the standard."
            />

            <div className="form-row">

              <FormField
                label="Edition"
                value={
                  newStandard.edition
                }
                onChange={(value) =>
                  updateNewStandard(
                    "edition",
                    value
                  )
                }
                placeholder="2026"
              />

              <FormField
                label="Revision"
                value={
                  newStandard.revision
                }
                onChange={(value) =>
                  updateNewStandard(
                    "revision",
                    value
                  )
                }
                placeholder="Second Revision"
              />

            </div>

            <div className="form-row">

              <FormField
                label="Sector *"
                value={
                  newStandard.sector
                }
                onChange={(value) =>
                  updateNewStandard(
                    "sector",
                    value
                  )
                }
                placeholder="Electrical"
              />

              <div className="form-field">

                <label>
                  Status
                </label>

                <select
                  value={
                    newStandard.status
                  }
                  onChange={(event) =>
                    updateNewStandard(
                      "status",
                      event.target.value
                    )
                  }
                >

                  <option value="CURRENT">
                    CURRENT
                  </option>

                  <option value="NOT_VERIFIED">
                    NOT_VERIFIED
                  </option>

                </select>

              </div>

            </div>

            <div className="form-row">

              <FormField
                label="Source"
                value={
                  newStandard.source
                }
                onChange={(value) =>
                  updateNewStandard(
                    "source",
                    value
                  )
                }
                placeholder="BIS LIMS"
              />

              <FormField
                label="Source URL"
                value={
                  newStandard.sourceUrl
                }
                onChange={(value) =>
                  updateNewStandard(
                    "sourceUrl",
                    value
                  )
                }
                placeholder="https://lims.bis.gov.in/..."
              />

            </div>

            <div className="form-field">

              <label>
                Amendments
              </label>

              <label className="checkbox-field">

                <input
                  type="checkbox"
                  checked={
                    newStandard.hasAmendments
                  }
                  onChange={(event) =>
                    updateNewStandard(
                      "hasAmendments",
                      event.target.checked
                    )
                  }
                />

                <span>
                  Verified amendment
                  information exists
                </span>

              </label>

            </div>

            <FormField
              label="Latest Amendment"
              value={
                newStandard.latestAmendment
              }
              onChange={(value) =>
                updateNewStandard(
                  "latestAmendment",
                  value
                )
              }
              placeholder="Example: Amendment No. 1:2025"
            />

            <FormField
              label="Status Evidence"
              value={
                newStandard.statusEvidence
              }
              onChange={(value) =>
                updateNewStandard(
                  "statusEvidence",
                  value
                )
              }
              textarea
              placeholder="Record the evidence supporting the status, edition, revision, or amendment information."
            />

            {addStandardMessage && (

              <div className="error">

                <b>!</b>

                <span>
                  {addStandardMessage}
                </span>

              </div>

            )}

            <div className="input-footer">

              <span>
                Add only verified information
                from an authoritative source.
              </span>

              <button
                type="submit"
                className="primary-button"
                disabled={
                  addStandardLoading
                }
              >

                {addStandardLoading ? (

                  <>
                    <Spinner />
                    Adding...
                  </>

                ) : (

                  <>
                    Add Standard
                    <b>→</b>
                  </>

                )}

              </button>

            </div>

          </form>

        </section>

      )}

      {/* STANDARDS LIST */}

      <section className="standards-library-panel">

        <div className="panel-title">

          <div>

            <strong>
              Standards
            </strong>

            <span>
              {totalStandards} records
            </span>

          </div>

          <button
            className="secondary-button"
            onClick={
              onRefresh
            }
            disabled={loading}
          >
            {loading
              ? "Loading..."
              : "Refresh"}
          </button>

        </div>

        <div className="standards-search">

          <input
            type="text"
            value={search}
            onChange={(event) =>
              setSearch(
                event.target.value
              )
            }
            placeholder="Search IS number, title, scope, sector..."
          />

        </div>

        {error && (

          <div className="error">

            <b>!</b>

            <span>
              {error}
            </span>

          </div>

        )}

        {loading ? (

          <div className="library-empty">

            <Spinner />

            Loading standards...

          </div>

        ) : standards.length === 0 ? (

          <div className="library-empty">
            No standards found.
          </div>

        ) : (

          <div className="standards-list">

            {standards.map(
              (standard) => (

                <div
                  className="standard-library-row"
                  key={
                    standard.id ||
                    standard.isNumber
                  }
                >

                  <div className="standard-library-main">

                    <strong>
                      {standard.isNumber}
                    </strong>

                    <span>
                      {standard.title}
                    </span>

                    {standard.scope && (

                      <p>
                        {standard.scope}
                      </p>

                    )}

                  </div>

                  <div className="standard-library-meta">

                    <span>
                      {standard.sector ||
                        "—"}
                    </span>

                    <span>
                      {standard.edition ||
                        "—"}
                    </span>

                    <Status
                      status={
                        standard.status
                      }
                    />

                  </div>

                </div>

              )
            )}

          </div>

        )}

      </section>

    </div>
  );
}

/* =========================================================
   RELATIONSHIPS VIEW
   ========================================================= */

function RelationshipsView({
  relationships,
  loading,
  error,
}) {
  return (
    <div className="relationships-page">

      <section className="title-section">

        <div>

          <span className="section-kicker">
            KNOWLEDGE GRAPH
          </span>

          <h1>
            Standard Relationships
          </h1>

          <p>
            Explore verified relationships between
            Indian Standards and their supporting
            evidence.
          </p>

        </div>

      </section>

      {loading && (

        <div className="empty-state">

          <Spinner />

          <span>
            Loading verified relationships...
          </span>

        </div>

      )}

      {error && (

        <div className="error">

          <b>!</b>

          <span>
            {error}
          </span>

        </div>

      )}

      {!loading &&
        !error &&
        relationships.length === 0 && (

          <div className="empty-state">

            <strong>
              No verified relationships found.
            </strong>

            <span>
              Verified standard relationships
              will appear here.
            </span>

          </div>

        )}

      {!loading &&
        !error &&
        relationships.length > 0 && (

          <section className="relationships-panel">

            <div className="panel-title">

              <div>

                <strong>
                  Verified Relationships
                </strong>

                <span>
                  {relationships.length} relationships
                </span>

              </div>

              <small>
                Evidence status: VERIFIED
              </small>

            </div>

            <div className="relationships-list">

              {relationships.map(
                (relationship, index) => (

                  <article
                    className="relationship-card"
                    key={`${relationship.sourceIsNumber}-${relationship.targetIsNumber}-${relationship.relationshipType}-${index}`}
                  >

                    {/* SOURCE */}

                    <div className="relationship-standard">

                      <span className="relationship-label">
                        SOURCE
                      </span>

                      <strong>
                        {
                          relationship.sourceIsNumber
                        }
                      </strong>

                      <span>
                        {
                          relationship.sourceTitle
                        }
                      </span>

                      <small>
                        Edition:{" "}
                        {
                          relationship.sourceEdition ||
                          "N/A"
                        }
                      </small>

                      {relationship.sourceStatus && (

                        <small>
                          Status:{" "}
                          {
                            relationship.sourceStatus
                          }
                        </small>

                      )}

                    </div>

                    {/* RELATIONSHIP */}

                    <div className="relationship-middle">

                      <span className="relationship-type">
                        {
                          relationship.relationshipType ||
                          "RELATIONSHIP"
                        }
                      </span>

                      <span className="relationship-arrow">
                        →
                      </span>

                      <span className="verified-badge">
                        VERIFIED
                      </span>

                    </div>

                    {/* TARGET */}

                    <div className="relationship-standard">

                      <span className="relationship-label">
                        TARGET
                      </span>

                      <strong>
                        {
                          relationship.targetIsNumber
                        }
                      </strong>

                      <span>
                        {
                          relationship.targetTitle
                        }
                      </span>

                      <small>
                        Edition:{" "}
                        {
                          relationship.targetEdition ||
                          "N/A"
                        }
                      </small>

                      {relationship.targetStatus && (

                        <small>
                          Status:{" "}
                          {
                            relationship.targetStatus
                          }
                        </small>

                      )}

                    </div>

                    {/* EVIDENCE */}

                    {(relationship.description ||
                      relationship.source ||
                      relationship.sourceUrl) && (

                      <div className="relationship-description">

                        <span>
                          EVIDENCE
                        </span>

                        {relationship.description && (

                          <p>
                            {
                              relationship.description
                            }
                          </p>

                        )}

                        {relationship.source && (

                          <small>
                            Source:{" "}
                            {relationship.source}
                          </small>

                        )}

                        {relationship.sourceUrl && (

                          <a
                            href={
                              relationship.sourceUrl
                            }
                            target="_blank"
                            rel="noreferrer"
                          >
                            Open source ↗
                          </a>

                        )}

                      </div>

                    )}

                  </article>

                )
              )}

            </div>

          </section>

        )}

    </div>
  );
}

/* =========================================================
   FORM FIELD
   ========================================================= */

function FormField({
  label,
  value,
  onChange,
  placeholder,
  textarea = false,
}) {
  return (
    <div className="form-field">

      <label>
        {label}
      </label>

      {textarea ? (

        <textarea
          value={value}
          onChange={(event) =>
            onChange(
              event.target.value
            )
          }
          placeholder={
            placeholder
          }
        />

      ) : (

        <input
          type="text"
          value={value}
          onChange={(event) =>
            onChange(
              event.target.value
            )
          }
          placeholder={
            placeholder
          }
        />

      )}

    </div>
  );
}

/* =========================================================
   NAV BUTTON
   ========================================================= */

function NavButton({
  active,
  onClick,
  icon,
  text,
}) {
  return (
    <button
      className={`nav-button ${
        active ? "active" : ""
      }`}
      onClick={onClick}
    >
      <span>{icon}</span>
      {text}
    </button>
  );
}

/* =========================================================
   METRIC
   ========================================================= */

function Metric({
  label,
  value,
  className = "",
}) {
  return (
    <div
      className={`metric ${className}`}
    >
      <span>
        {label}
      </span>

      <strong>
        {value}
      </strong>
    </div>
  );
}

/* =========================================================
   STATUS
   ========================================================= */

function Status({ status }) {
  const type =
    status === "RECOMMENDED"
      ? "recommended"
      : status === "POTENTIAL"
      ? "potential"
      : status === "CURRENT"
      ? "current"
      : status === "NOT_VERIFIED"
      ? "not-verified"
      : "insufficient";

  return (
    <span
      className={`status ${type}`}
    >
      <i />
      {formatStatus(status)}
    </span>
  );
}

function getRecommendationCategory(result) {
  if (!result) {
    return "INSUFFICIENT_EVIDENCE";
  }

  if (result.recommendationStatus === "RECOMMENDED") {
    return "RECOMMENDED";
  }

  if (result.recommendationStatus === "POTENTIAL") {
    return "POTENTIAL";
  }

  return "INSUFFICIENT_EVIDENCE";
}
/* =========================================================
   DETAILS
   ========================================================= */

function Details({ standard }) {
  const requirements =
    standard.matchedRequirements ||
    [];

  const related =
    standard.relatedStandards ||
    [];

  const certifications =
    standard.certificationRequirements ||
    [];

  const version =
    standard.versionEvidence;

  return (
    <aside className="details">

      {/* HEADER */}

      <div className="details-header">

        <div>

          <span>
            {standard.isNumber}
          </span>

          <h3>
            {standard.title}
          </h3>

        </div>

        <Status
          status={
            standard.recommendationStatus
          }
        />

      </div>

      {/* SUMMARY */}

      <div className="summary">

        <div>

          <span>
            RELEVANCE
          </span>

          <strong>
            {formatStatus(
              standard.relevanceType
            )}
          </strong>

        </div>

        <div>

          <span>
            COVERAGE
          </span>

          <strong>
            {(
              standard.coverage * 100
            ).toFixed(1)}
            %
          </strong>

        </div>

        <div>

          <span>
            BEST SCORE
          </span>

          <strong>
            {standard.bestScore !==
            undefined
              ? standard.bestScore.toFixed(
                  3
                )
              : "—"}
          </strong>

        </div>

      </div>

      {/* WHY */}

      <DetailBlock
        title="WHY THIS STANDARD"
      >

        <p className="reason">
          {standard.relevanceReason ||
            "No relevance explanation is available."}
        </p>

      </DetailBlock>

      {/* REQUIREMENT EVIDENCE */}

      <DetailBlock
        title={`REQUIREMENT EVIDENCE · ${requirements.length}`}
      >

        {requirements.length === 0 ? (

          <Empty>
            No requirement-level evidence
            was established.
          </Empty>

        ) : (

          <div className="requirements">

            {requirements.map(
              (match, index) => (

                <div
                  className="requirement"
                  key={index}
                >

                  <div className="requirement-top">

                    <strong>
                      {match.category}
                    </strong>

                    <span
  className={
    match.relevanceType ===
    "PRODUCT_APPLICATION_SPECIFIC"
      ? "direct"
      : match.relevanceType ===
        "INDIRECT_RELATIONSHIP"
      ? "potential"
      : "not-proven"
  }
>
  {formatStatus(match.relevanceType)}
</span>

                  </div>

                  <p>
                    {match.requirement}
                  </p>

                  <small>
                    Retrieval score:{" "}
                    <b>
                      {match.score !==
                      undefined
                        ? match.score.toFixed(
                            3
                          )
                        : "—"}
                    </b>
                  </small>

                </div>

              )
            )}

          </div>

        )}

      </DetailBlock>

      {/* VERSION EVIDENCE */}

      <DetailBlock
        title="VERSION EVIDENCE"
      >

        {version ? (

          <>

            <div className="version-grid">

              <Info
                label="Status"
                value={
                  version.status ||
                  "Not verified"
                }
              />

              <Info
                label="Edition"
                value={
                  version.edition ||
                  "Not available"
                }
              />

              <Info
                label="Revision"
                value={
                  version.revision ||
                  "Not available"
                }
              />

              <Info
                label="Amendments"
                value={
                  version.hasAmendments
                    ? "Yes"
                    : "No"
                }
              />

            </div>

            {version.statusEvidence && (

              <div className="evidence-note">

                <span>
                  Evidence
                </span>

                <p>
                  {
                    version.statusEvidence
                  }
                </p>

              </div>

            )}

            {version.sourceUrl && (

              <a
                className="source-link"
                href={
                  version.sourceUrl
                }
                target="_blank"
                rel="noreferrer"
              >
                Open BIS Source ↗
              </a>

            )}

          </>

        ) : (

          <Empty>
            Version evidence is unavailable.
          </Empty>

        )}

      </DetailBlock>

      {/* RELATED STANDARDS */}

      <DetailBlock
        title={`RELATED STANDARDS · ${related.length}`}
      >

        {related.length === 0 ? (

          <Empty>
            No verified related-standard
            relationships were found.
          </Empty>

        ) : (

          <div className="related">

            {related.map(
              (item, index) => (

                <div
                  className="related-item"
                  key={index}
                >

                  <div>

                    <strong>
                      {item.isNumber}
                    </strong>

                    <span>
                      {item.title}
                    </span>

                  </div>

                  <small>
                    {item.relationships?.join(
                      " · "
                    ) ||
                      "RELATED"}
                  </small>

                </div>

              )
            )}

          </div>

        )}

      </DetailBlock>

      {/* CERTIFICATION */}

      <DetailBlock
        title={`CERTIFICATION EVIDENCE · ${certifications.length}`}
      >

        {certifications.length === 0 ? (

          <Empty>
            No certification evidence is
            attached to this standard.
          </Empty>

        ) : (

          certifications.map(
            (item, index) => (

              <div
                className="certification"
                key={index}
              >

                <div>

                  <strong>
                    {
                      item.certificationType
                    }
                  </strong>

                  <span>
                    {
                      item.requirementStatus
                    }
                  </span>

                </div>

                <p>
                  {
                    item.requirementDescription
                  }
                </p>

                <small>
                  Source: {item.source}
                </small>

              </div>

            )
          )

        )}

      </DetailBlock>

    </aside>
  );
}

/* =========================================================
   DETAIL BLOCK
   ========================================================= */

function DetailBlock({
  title,
  children,
}) {
  return (
    <section className="detail-block">

      <span className="detail-title">
        {title}
      </span>

      {children}

    </section>
  );
}

/* =========================================================
   INFO
   ========================================================= */

function Info({
  label,
  value,
}) {
  return (
    <div className="info">

      <span>
        {label}
      </span>

      <strong>
        {value}
      </strong>

    </div>
  );
}

/* =========================================================
   EMPTY
   ========================================================= */

function Empty({
  children,
}) {
  return (
    <p className="empty">
      {children}
    </p>
  );
}

/* =========================================================
   SPINNER
   ========================================================= */

function Spinner() {
  return (
    <i className="spinner" />
  );
}

/* =========================================================
   PLACEHOLDER
   ========================================================= */

function Placeholder({
  title,
  onBack,
}) {
  return (
    <div className="placeholder">

      <span className="section-kicker">
        WORKSPACE
      </span>

      <h1>
        {title}
      </h1>

      <p>
        This section will be connected to
        the corresponding backend
        functionality.
      </p>

      <button
        className="primary-button"
        onClick={onBack}
      >
        ← New Analysis
      </button>

    </div>
  );
}

/* =========================================================
   HISTORY HELPERS
   ========================================================= */
function getResultCounts(analysisResults) {
  const safeResults = Array.isArray(analysisResults)
    ? analysisResults
    : [];

  return {
    analyzed: safeResults.length,

    recommended: safeResults.filter(
      (r) => getRecommendationCategory(r) === "RECOMMENDED"
    ).length,

    potential: safeResults.filter(
      (r) => getRecommendationCategory(r) === "POTENTIAL"
    ).length,

    insufficient: safeResults.filter(
      (r) => getRecommendationCategory(r) === "INSUFFICIENT_EVIDENCE"
    ).length,
  };
}

function getHistoryPreview(
  input
) {
  if (!input) {
    return "No specification preview available.";
  }

  const normalized =
    String(input)
      .replace(/\s+/g, " ")
      .trim();

  if (normalized.length <= 180) {
    return normalized;
  }

  return `${normalized.slice(
    0,
    180
  )}...`;
}

function formatHistoryDate(
  value
) {
  if (!value) {
    return "Unknown date";
  }

  const date =
    new Date(value);

  if (
    Number.isNaN(
      date.getTime()
    )
  ) {
    return "Unknown date";
  }

  return date.toLocaleString(
    undefined,
    {
      dateStyle: "medium",
      timeStyle: "short",
    }
  );
}

/* =========================================================
   GENERAL HELPERS
   ========================================================= */

function formatStatus(status) {
  if (!status) {
    return "Not available";
  }

  return status
    .replaceAll("_", " ")
    .toLowerCase()
    .replace(
      /\b\w/g,
      (letter) =>
        letter.toUpperCase()
    );
}

function formatFileSize(bytes) {
  if (!bytes) {
    return "0 KB";
  }

  if (
    bytes <
    1024 * 1024
  ) {
    return `${(
      bytes / 1024
    ).toFixed(1)} KB`;
  }

  return `${(
    bytes /
    (1024 * 1024)
  ).toFixed(2)} MB`;
}

export default App;