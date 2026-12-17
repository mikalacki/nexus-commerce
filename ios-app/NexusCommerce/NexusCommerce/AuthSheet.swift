import SwiftUI

public struct AuthSheet: View {
    @EnvironmentObject private var viewModel: StoreViewModel
    @Environment(\.dismiss) private var dismiss

    @State private var mode: Mode = .login
    @State private var email: String = ""
    @State private var password: String = ""
    @State private var fullName: String = ""

    public init() {}

    public var body: some View {
        NavigationStack {
            Form {
                Picker("Mode", selection: $mode) {
                    Text("Login").tag(Mode.login)
                    Text("Register").tag(Mode.register)
                }
                .pickerStyle(.segmented)

                if mode == .register {
                    TextField("Full name", text: $fullName)
                    #if os(iOS)
                        .textContentType(.name)
                        .autocorrectionDisabled()
                    #endif
                }
                TextField("Email", text: $email)
                #if os(iOS)
                    .keyboardType(.emailAddress)
                    .textContentType(.username)
                    .textInputAutocapitalization(.never)
                #endif
                SecureField("Password", text: $password)
                #if os(iOS)
                    .textContentType(.password)
                #endif

                if let message = viewModel.errorMessage {
                    Text(message)
                        .font(.footnote)
                        .foregroundStyle(.white)
                        .padding(8)
                        .frame(maxWidth: .infinity)
                        .background(.red.opacity(0.9), in: RoundedRectangle(cornerRadius: 8))
                }

                Button(action: submit) {
                    if viewModel.isLoading {
                        ProgressView()
                            .frame(maxWidth: .infinity)
                    } else {
                        Text(mode == .login ? "Sign In" : "Create Account")
                            .frame(maxWidth: .infinity)
                    }
                }
                .buttonStyle(.borderedProminent)
                .disabled(viewModel.isLoading || email.isEmpty || password.isEmpty || (mode == .register && fullName.isEmpty))
            }
            .navigationTitle(mode == .login ? "Sign In" : "Register")
#if os(iOS)
            .toolbar { ToolbarItem(placement: .topBarTrailing) { Button("Done") { dismiss() } } }
#else
            .toolbar { ToolbarItem(placement: .automatic) { Button("Done") { dismiss() } } }
#endif
        }
    }

    private func submit() {
        Task {
            if mode == .login {
                await viewModel.login(email: email, password: password)
            } else {
                await viewModel.register(email: email, password: password, fullName: fullName)
            }
            if viewModel.isAuthenticated { dismiss() }
        }
    }

    private enum Mode { case login, register }
}

#Preview { AuthSheet().environmentObject(StoreViewModel()) }
