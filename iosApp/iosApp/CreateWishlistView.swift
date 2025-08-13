import SwiftUI
import shared

struct CreateWishlistView: View {
    @EnvironmentObject var appState: AppState
    @Environment(\.dismiss) private var dismiss
    
    @State private var title = ""
    @State private var description = ""
    @State private var selectedType = WishlistType.birthday
    @State private var selectedDate = Date()
    @State private var showingDatePicker = false
    
    var body: some View {
        NavigationView {
            Form {
                Section("Wishlist Details") {
                    TextField("Wishlist Title", text: $title)
                    TextField("Description (Optional)", text: $description, axis: .vertical)
                        .lineLimit(3)
                }
                
                Section("Type") {
                    Picker("Wishlist Type", selection: $selectedType) {
                        HStack {
                            Image(systemName: "birthday.cake")
                            Text("Birthday")
                        }.tag(WishlistType.birthday)
                        
                        HStack {
                            Image(systemName: "star")
                            Text("Christmas")
                        }.tag(WishlistType.christmas)
                    }
                    .pickerStyle(.segmented)
                }
                
                Section("Event Date") {
                    DatePicker(
                        "Event Date",
                        selection: $selectedDate,
                        in: Date()...,
                        displayedComponents: .date
                    )
                    .datePickerStyle(.compact)
                }
                
                Section("Quick Options") {
                    HStack(spacing: 12) {
                        Button("Next Month") {
                            selectedDate = Calendar.current.date(byAdding: .month, value: 1, to: Date()) ?? Date()
                        }
                        .buttonStyle(.bordered)
                        .frame(maxWidth: .infinity)
                        
                        Button("Christmas") {
                            var components = Calendar.current.dateComponents([.year], from: Date())
                            components.month = 12
                            components.day = 25
                            
                            if let christmasDate = Calendar.current.date(from: components),
                               christmasDate < Date() {
                                components.year! += 1
                                selectedDate = Calendar.current.date(from: components) ?? Date()
                            } else {
                                selectedDate = christmasDate ?? Date()
                            }
                            selectedType = .christmas
                        }
                        .buttonStyle(.bordered)
                        .frame(maxWidth: .infinity)
                    }
                }
            }
            .navigationTitle("Create Wishlist")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button("Cancel") {
                        dismiss()
                    }
                }
                
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Create") {
                        createWishlist()
                    }
                    .disabled(title.isEmpty)
                }
            }
        }
    }
    
    private func createWishlist() {
        guard let currentUser = appState.currentUser else { return }
        
        let eventDateMillis = Int64(selectedDate.timeIntervalSince1970 * 1000)
        
        Task {
            do {
                _ = try await appState.app.createWishlist(
                    userId: currentUser.id,
                    title: title,
                    type: selectedType,
                    eventDate: eventDateMillis,
                    description: description.isEmpty ? nil : description
                )
                
                DispatchQueue.main.async {
                    self.dismiss()
                }
            } catch {
                print("Error creating wishlist: \(error)")
            }
        }
    }
}