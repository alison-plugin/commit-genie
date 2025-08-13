# ✨ Commit Genie

**Commit Genie** is an intelligent IntelliJ IDEA plugin that helps you write better and more consistent Git commit messages by providing conventional commit type suggestions. It combines manual selection with AI-powered analysis to suggest the most appropriate commit types based on your staged changes.

---

## 🚀 Features

### Manual Commit Type Selection
- **Context Menu Integration**: Right-click in commit message editor to access commit type selection
- **Conventional Commit Types**: Supports all standard types (`feat`, `fix`, `docs`, `chore`, etc.)
- **Smart Message Handling**: Automatically prefills commit messages with selected types
- **Keyboard Shortcut**: Quick access with `Alt+C`

### 🔮 AI-Powered Suggestions
- **Intelligent Analysis**: Uses Google Gemini AI to analyze your staged git changes
- **Automatic Suggestions**: Suggests the most appropriate conventional commit type
- **Background Processing**: Non-blocking UI with progress indicators
- **Smart Integration**: Replaces existing commit type prefixes or adds new ones
- **AI Keyboard Shortcut**: Quick access with `Alt+Shift+C`

### Additional Features
- **Settings Panel**: Secure API key configuration in IDE settings
- **Error Handling**: Comprehensive error handling with user-friendly messages
- **Fallback Support**: Environment variable support for API key configuration
- **Professional Integration**: Seamless integration with IntelliJ's commit dialog

---

## 📦 Installation

### From JetBrains Marketplace
1. Go to `Settings → Plugins → Marketplace` (or `Preferences → Plugins → Marketplace` on macOS)
2. Search for **Commit Genie**
3. Click **Install**
4. Restart IntelliJ IDEA

### Manual Installation
1. Download the latest `.zip` file from the [Releases page](https://github.com/alison-plugin/commit-genie/releases)
2. Go to `Settings → Plugins → Install Plugin from Disk`
3. Select the downloaded `.zip` file
4. Restart IntelliJ IDEA

---

## ⚙️ Configuration

### AI-Powered Suggestions Setup

To use AI-powered commit suggestions, you need to configure your Google Gemini API key:

#### Option 1: IDE Settings (Recommended)
1. Go to `Settings → Tools → Commit Genie` (or `Preferences → Tools → Commit Genie` on macOS)
2. Enter your Gemini API key in the provided field
3. Click **Apply** or **OK**

#### Option 2: Environment Variable
Set the `GEMINI_API_KEY` environment variable before starting your IDE:
```bash
export GEMINI_API_KEY="your-api-key-here"
```

#### Getting a Gemini API Key
1. Visit [Google AI Studio](https://makersuite.google.com/app/apikey)
2. Sign in with your Google account
3. Create a new API key
4. Copy the key and paste it in the plugin settings

**Privacy Note**: Your API key is stored locally and never shared with third parties.

---

## 🧑‍💻 Usage

### Manual Commit Type Selection
1. Open the Git commit dialog (`VCS → Commit` or `Ctrl+K`/`Cmd+K`)
2. Right-click in the commit message editor
3. Select **"Select Commit Type"** or use the shortcut `Alt+C`
4. Choose a commit type from the popup list
5. The message will be prefilled, e.g., `feat: `

### 🔮 AI-Powered Commit Type Suggestions
1. **Stage your changes** in Git:
   ```bash
   git add your-modified-files
   ```
2. Open the Git commit dialog (`VCS → Commit` or `Ctrl+K`/`Cmd+K`)
3. Right-click in the commit message editor
4. Select **"🔮 Suggest Commit Type (AI)"** or use the shortcut `Alt+Shift+C`
5. The AI will analyze your staged changes and suggest the most appropriate commit type
6. The suggested type will be automatically applied to your commit message

---

## 🎯 Demo: Example Workflow

Here's a complete example of using the AI-powered suggestion feature:

```bash
# 1. Make some changes to your code
echo "export function newFeature() { return 'hello world'; }" >> src/utils.js

# 2. Stage the changes
git add src/utils.js

# 3. Open commit dialog in IntelliJ IDEA
# 4. Press Alt+Shift+C or right-click → "🔮 Suggest Commit Type (AI)"
# 5. Result: "feat: " is automatically inserted into commit message
# 6. Complete your commit message: "feat: add new utility function"
```

### What Happens Behind the Scenes
1. **Analysis**: The plugin retrieves your staged changes using `git diff --cached`
2. **AI Processing**: Sends the diff to Gemini API with a specialized prompt
3. **Suggestion**: Receives and validates the suggested commit type
4. **Application**: Inserts the suggested type into your commit message

---

## 📖 Supported Conventional Commit Types

| Type       | Description                                                  |
|------------|--------------------------------------------------------------|
| `feat`     | A new feature                                                |
| `fix`      | A bug fix                                                    |
| `docs`     | Documentation only changes                                   |
| `style`    | Changes that do not affect the meaning of the code           |
| `refactor` | A code change that neither fixes a bug nor adds a feature    |
| `perf`     | A code change that improves performance                      |
| `test`     | Adding missing tests or correcting existing ones             |
| `build`    | Changes that affect the build system or external dependencies |
| `ci`       | Changes to CI configuration files and scripts                |
| `chore`    | Other changes that don't modify src or test files            |
| `revert`   | Reverts a previous commit                                    |

---

## ⌨️ Keyboard Shortcuts

| Action                          | Shortcut           |
|---------------------------------|--------------------|
| Select Commit Type (Manual)     | `Alt + C`          |
| Suggest Commit Type (AI)        | `Alt + Shift + C`  |

---

## 🛠️ Troubleshooting

### Common Issues

#### "No Git repository found"
- **Solution**: Ensure you're working in a git-initialized project
- **Check**: Run `git status` in your project directory to verify

#### "Could not find commit message field"
- **Solution**: Make sure you're in the Git commit dialog when using the action
- **Check**: Open the commit dialog with `VCS → Commit` before using shortcuts

#### "AI suggestion failed: GEMINI_API_KEY environment variable is not set"
- **Solution**: Configure your API key in Settings → Tools → Commit Genie
- **Alternative**: Set the `GEMINI_API_KEY` environment variable

#### "No staged changes found"
- **Solution**: Stage your changes first using `git add your-files`
- **Check**: Run `git diff --cached` to verify you have staged changes

#### API timeout errors
- **Solution**: Check your internet connection
- **Check**: Verify your API key is valid and has remaining quota
- **Retry**: The operation is safe to retry

### Error Messages Reference

| Error Type | Message | Solution |
|------------|---------|----------|
| No API Key | `AI suggestion failed: Gemini API key is not configured` | Configure API key in settings |
| No Changes | `No staged changes found. Please stage your changes first.` | Run `git add` on your files |
| Network | `Network error: Connection timeout` | Check internet connection |
| Invalid Response | `AI could not determine an appropriate commit type` | Try again or use manual selection |

---

## 🏗️ Technical Architecture

### Core Components
- **`GeminiCommitSuggester`** - AI integration service for Gemini API communication
- **`CommitGenieSettings`** - Settings persistence and configuration management
- **`SuggestCommitTypeAction`** - UI action and workflow orchestration for AI suggestions
- **`SelectCommitTypeAction`** - Manual commit type selection handling
- **`CommitGenieConfigurable`** - Settings UI panel

### Key Features
- **Background Processing**: Non-blocking UI with progress indicators and cancellable operations
- **Smart Message Handling**: Detects and replaces existing commit type prefixes while preserving content
- **Robust Error Handling**: Comprehensive error handling with user-friendly messages and logging
- **Professional Integration**: Proper IntelliJ plugin architecture with Git4Idea integration

### Implementation Highlights
- Service-based architecture following IntelliJ patterns
- Proper error handling with custom exceptions (`GeminiApiException`)
- Background task processing with progress indication
- Git integration using Git4Idea APIs (`GitLineHandler`, `GitCommand.DIFF`)
- JSON handling using Gson (IntelliJ compatible)
- Secure settings storage with `PersistentStateComponent`

---

## 🧪 Testing

### Running Tests
```bash
# Run all unit tests
./gradlew test

# Run specific test class
./gradlew test --tests "GeminiCommitSuggesterTest"
```

### Test Coverage
- **Unit Tests**: Comprehensive coverage for all core functionality
- **Integration Tests**: Git repository functionality and staged changes detection
- **Error Handling**: Validation of API key handling, network errors, and edge cases
- **UI Components**: Testing of action behavior and settings persistence

### Manual Testing Scenarios
1. **Happy Path**: Stage feature changes, use AI suggestion
2. **No API Key**: Remove API key, verify error handling
3. **No Staged Changes**: Use suggestion without staging, verify warning
4. **Network Issues**: Test timeout handling
5. **Existing Commit Type**: Verify prefix replacement behavior

---

## 🛠 Development

### Requirements
- IntelliJ Platform **2022.3** or newer
- Java **11** or newer
- Gradle **8.x**

### Build Instructions
```bash
# Build the plugin
./gradlew buildPlugin

# Run in sandbox environment
./gradlew runIde

# Run tests
./gradlew test

# Generate plugin distribution
./gradlew buildPlugin
```

### Project Structure
```
src/
├── main/kotlin/io/alison/commitgenie/
│   ├── action/           # UI actions (Select, Suggest)
│   ├── handler/          # Commit dialog integration
│   ├── model/            # Data models (CommitType)
│   ├── service/          # Core services (AI, CommitType)
│   ├── settings/         # Configuration and UI
│   ├── ui/               # UI components
│   └── util/             # Utility classes
├── test/kotlin/          # Unit tests
└── resources/META-INF/   # Plugin configuration
```

---

## 🤝 Contributing

Pull requests are welcome! For major changes, please open an issue first to discuss what you'd like to change.

### Development Setup
1. Fork this repository
2. Clone your fork: `git clone https://github.com/your-username/commit-genie.git`
3. Create your feature branch: `git checkout -b my-feature`
4. Make your changes and add tests
5. Run tests: `./gradlew test`
6. Commit your changes: `git commit -am 'Add some feature'`
7. Push to the branch: `git push origin my-feature`
8. Submit a pull request

### Guidelines
- Follow existing code style and patterns
- Add unit tests for new functionality
- Update documentation as needed
- Ensure all tests pass before submitting

---

## 📄 License

This project is licensed under the MIT License.

Copyright © 2025 Alison Jung

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.

---

## 🔗 Links

- [Plugin Homepage](https://github.com/alison-plugin/commit-genie)
- [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/commit-genie)
- [Issue Tracker](https://github.com/alison-plugin/commit-genie/issues)
- [Google AI Studio](https://makersuite.google.com/app/apikey) (for API keys)
- [Conventional Commits Specification](https://www.conventionalcommits.org/)