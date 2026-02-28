/*-------------LOTS--------------*/
document.addEventListener('DOMContentLoaded', function () {
    // Vineyard selection
    const vineyardSelect = document.getElementById('vineyardSelect');
    vineyardSelect.addEventListener('change', function () {
        var vineyardId = this.value;
        var createLotButton = document.getElementById('createLotButton');
        
        if (vineyardId) {
            createLotButton.style.display = 'inline-block';  // Show the "Create Lot" button
            document.getElementById('vineyardIdInput').value = vineyardId;  // Set hidden field to store vineyardId

            // Fetch and display the lots for the selected vineyard
            fetch(`/myLots/${vineyardId}/lots`)
                .then(response => response.json())
                .then(data => {
                    displayLotCards(data);  
                })
                .catch(error => {
                    console.error('Error fetching lots:', error);
                });
        } else {
            // Hide the button if no vineyard selected
            createLotButton.style.display = 'none';  
            document.getElementById('lotCards').innerHTML = '';  
        }
    });

    // Create Lot form submission
    const lotForm = document.getElementById('lotForm');
    if (lotForm) {
        lotForm.addEventListener('submit', async function (event) {
            event.preventDefault(); 

            const formData = new FormData(lotForm);
            const lotData = {
                lotName: formData.get('lotName'),
                location: formData.get('location'), 
                size: formData.get('size'),
                grapeType: formData.get('grapeType'),
                vineyard: { vineyardId: formData.get('vineyardId') },  
                latitude: parseFloat(document.getElementById('latitude').value),  // Get latitude from hidden input
                longitude: parseFloat(document.getElementById('longitude').value),  // Get longitude from hidden input
            };

            try {
                const response = await fetch('/myLots', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    // Send the data as JSON
                    body: JSON.stringify(lotData)  
                });

                if (response.ok) {
                    const newLot = await response.json();  
                    // Close the modal
                    $('#createLotModal').modal('hide');

                    // Re-fetch and display the updated lot cards for the selected vineyard
                    const vineyardId = document.getElementById('vineyardIdInput').value;
                    fetch(`/myLots/${vineyardId}/lots`)
                        .then(response => response.json())
                        .then(data => {
                            displayLotCards(data); // Display all lots again, including the new one
                        })
                        .catch(error => {
                            console.error('Error fetching lots:', error);
                        });

                    // Success message
                    alert('Lot created successfully!');
                } else {
                    alert('Error creating lot.');
                }
            } catch (error) {
                console.error('Error:', error);
                alert('Error creating lot.');
            }
        });
    }
});

/*-------------Google API --------------*/
let latitude, longitude, map, marker, geocoder;

function initMap() {
    // Initialize the map centered at 0,0 (default)
    map = new google.maps.Map(document.getElementById("map"), {
        center:   { lat: 40.4168, lng: -3.7038 }, // Coordinates for Europe (approximate center),
        zoom: 4,
    });

    // Set up the Google Places Autocomplete for the location input
    const input = document.getElementById("locationInput");
    const autocomplete = new google.maps.places.Autocomplete(input);

    marker = new google.maps.Marker({
        map: map,
        draggable: true,  // Allow the marker to be dragged
    });

    // Initialize the Geocoder
    geocoder = new google.maps.Geocoder();

    autocomplete.addListener("place_changed", function() {
        const place = autocomplete.getPlace();
        if (!place.geometry) {
            console.log("Place has no geometry");
            return;
        }

        // Set the marker position to the selected place
        marker.setPosition(place.geometry.location);
        latitude = place.geometry.location.lat();
        longitude = place.geometry.location.lng();

        // Update latitude and longitude 
        document.getElementById('latitude').value = latitude;
        document.getElementById('longitude').value = longitude;

        // Set the map's center to the selected place
        map.setCenter(place.geometry.location);

        geocodeLatLng(latitude, longitude);
    });

    // Update the marker position and latitude/longitude
    google.maps.event.addListener(map, 'click', function(event) {
        marker.setPosition(event.latLng);
        latitude = event.latLng.lat();
        longitude = event.latLng.lng();

        // Update the hidden latitude and longitude fields
        document.getElementById('latitude').value = latitude;
        document.getElementById('longitude').value = longitude;

        geocodeLatLng(latitude, longitude);
    });

    // Adding an event listener for the dragend event of the marker
    google.maps.event.addListener(marker, 'dragend', function() {
        latitude = marker.getPosition().lat();
        longitude = marker.getPosition().lng();

    
        document.getElementById('latitude').value = latitude;
        document.getElementById('longitude').value = longitude;

      
        geocodeLatLng(latitude, longitude);
    });
}

// Convert latitude and longitude to an address
function geocodeLatLng(lat, lng) {
    const latLng = new google.maps.LatLng(lat, lng);
    
    geocoder.geocode({ 'location': latLng }, function(results, status) {
        if (status === google.maps.GeocoderStatus.OK) {
            if (results[0]) {
                // Fill the location input field with the address
                document.getElementById('location').value = results[0].formatted_address;
            } else {
                document.getElementById('location').value = 'No address found';
            }
        } else {
            document.getElementById('location').value = 'Geocoder failed due to: ' + status;
        }
    });
}

function displayLotCards(lots) {
    const lotCardsContainer = document.getElementById('lotCards');
    lotCardsContainer.innerHTML = '';  // Clear existing cards

    if (lots.length === 0) {
        lotCardsContainer.innerHTML = '<p>No lots available for this vineyard.</p>';
        return;
    }

    // Create and display lot cards
    lots.forEach(lot => {
        const cardColumn = document.createElement('div');
        cardColumn.classList.add('col-lg-4', 'col-md-6', 'mb-4');

        cardColumn.innerHTML = `
            <div class="card border-left-primary shadow h-100 py-2">
                <div class="card-body">
                    <div class="text-center">
                        <h5 class="card-title text-primary">${lot.lotName}</h5>
                        <p class="card-text"><strong>Location:</strong> ${lot.location}</p>
                        <p><strong>Latitude:</strong> ${lot.latitude}</p>
                        <p><strong>Longitude:</strong> ${lot.longitude}</p>
                        <p class="card-text"><strong>Size:</strong> ${lot.size} acres</p>
                        <p class="card-text"><strong>Grape Type:</strong> ${lot.grapeType}</p>
                        <a href="/lotInfo/${lot.lotId}" class="btn btn-primary">View</a>
                        <a href="/myLot/delete/${lot.lotId}" class="btn btn-danger">Delete</a>
                    </div>
                </div>
            </div>
        `;

        lotCardsContainer.appendChild(cardColumn);
    });
}

// Function to delete a lot
async function deleteLot(lotId) {
    const confirmation = confirm('Are you sure you want to delete this lot?');
    if (!confirmation) return;

    try {
        const response = await fetch(`/myLots/${lotId}`, {
            method: 'DELETE'
        });

        if (response.ok) {
            // Remove the lot card from the UI
            const lotCard = document.querySelector(`[data-lot-id="${lotId}"]`);
            if (lotCard) {
                lotCard.remove();
            }
            alert('Lot deleted successfully!');
        } else if (response.status === 403) {
            alert('You do not have permission to delete this lot.');
        } else if (response.status === 404) {
            alert('Lot not found.');
        } else {
            alert('Error deleting lot.');
        }
    } catch (error) {
        console.error('Error deleting lot:', error);
        alert('Error deleting lot.');
    }
}

// Function to display lot cards
function displayLotCards(lots) {
    const lotCardsContainer = document.getElementById('lotCards');
    lotCardsContainer.innerHTML = ''; // Clear existing cards

    if (lots.length === 0) {
        lotCardsContainer.innerHTML = '<p>No lots available for this vineyard.</p>';
        return;
    }

    // Create and display lot cards
    lots.forEach(lot => {
        const cardColumn = document.createElement('div');
        cardColumn.classList.add('col-lg-4', 'col-md-6', 'mb-4');
        cardColumn.setAttribute('data-lot-id', lot.lotId); // Add data attribute to identify the card

        cardColumn.innerHTML = `
            <div class="card border-left-primary shadow h-100 py-2">
                <div class="card-body">
                    <div class="text-center">
                        <h5 class="card-title text-primary">${lot.lotName}</h5>
                        <p class="card-text"><strong>Location:</strong> ${lot.location}</p>
                        <p><strong>Latitude:</strong> ${lot.latitude}</p>
                        <p><strong>Longitude:</strong> ${lot.longitude}</p>
                        <p class="card-text"><strong>Size:</strong> ${lot.size} acres</p>
                        <p class="card-text"><strong>Grape Type:</strong> ${lot.grapeType}</p>
                        <a href="/lotInfo/${lot.lotId}" class="btn btn-primary">View</a>
                        <button onclick="deleteLot(${lot.lotId})" class="btn btn-danger">Delete</button>
                    </div>
                </div>
            </div>
        `;

        lotCardsContainer.appendChild(cardColumn);
    });
}

