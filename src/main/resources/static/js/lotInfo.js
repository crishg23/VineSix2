

document.addEventListener('DOMContentLoaded', function () {
    const lotId = window.location.pathname.split("/").pop(); // Extracts lotId from the URL
    const actionTypeSelect = document.getElementById('actionType');
    const addActionButton = document.getElementById('addActionButton');
    const actionsList = document.getElementById('actionsList');
    let currentActionId = null; // Stores the action ID to be deleted

    // Add Action button
    addActionButton.addEventListener('click', async function () {
        const actionType = actionTypeSelect.value;
        const datePerformed = document.getElementById('datePerformed').value;
        const notes = document.getElementById('notes').value.trim();

        if (!actionType || !datePerformed) {
            alert('Please fill out all required fields.');
            return;
        }

        const action = {
            actionType: actionType,
            datePerformed: datePerformed,
            notes: notes,
            lot: { lotId: lotId } // Include the lot ID
        };

        // Disabling button to prevent duplicate submissions
        addActionButton.disabled = true; 
        try {
            const response = await fetch(`/lotInfo/${lotId}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(action)
            });

            if (response.ok) {
                const newAction = await response.json();

                // Add the new action to the list
                displayAction(newAction);
                alert('Action added successfully!');

                // Clear form fields
                actionTypeSelect.value = '';
                document.getElementById('datePerformed').value = '';
                document.getElementById('notes').value = '';
            } else {
                alert('Error adding action.');
            }
        } catch (error) {
            console.error('Error:', error);
            alert('Error adding action.');
        } finally {
            addActionButton.disabled = false; // Re-enable button
        }
    });

    // Display actions
    function displayAction(action) {
        const li = document.createElement('li');
        li.classList.add('list-group-item');
        li.innerHTML = `
            <strong>${action.actionType}</strong> on ${action.datePerformed}
            <p><strong>Notes:</strong> ${action.notes}</p>
            <button class="btn btn-warning btn-sm edit-action">Edit</button>
            <button class="btn btn-danger btn-sm delete-action" data-action-id="${action.actionId}">Delete</button>
        `;
        actionsList.appendChild(li);

        // Bind edit and delete buttons
        bindEditButton(li, action);
        bindDeleteButton(li, action.actionId);
    }

    // Fetch and display existing actions for the lot
    async function loadLotActions() {
        try {
            const response = await fetch(`/lotInfo/${lotId}/actions`);
            if (response.ok) {
                const actions = await response.json();
                actions.forEach(action => displayAction(action));
            } else {
                actionsList.innerHTML = '<li class="list-group-item text-danger">Failed to load actions.</li>';
            }
        } catch (error) {
            console.error('Error fetching actions:', error);
            actionsList.innerHTML = '<li class="list-group-item text-danger">Error fetching actions.</li>';
        }
    }

    // Load the actions 
    loadLotActions();

    function bindEditButton(listItem, action) {
        const editButton = listItem.querySelector('.edit-action');
        editButton.addEventListener('click', function () {
            document.getElementById('editActionType').value = action.actionType;
            document.getElementById('editDatePerformed').value = action.datePerformed;
            document.getElementById('editNotes').value = action.notes;
            document.getElementById('editActionId').value = action.actionId;

            $('#editActionModal').modal('show'); // Show the edit modal
        });
    }

    // Update action
    const saveEditActionButton = document.getElementById('saveEditActionButton');
    saveEditActionButton.addEventListener('click', async function () {
        const actionId = document.getElementById('editActionId').value;
        const actionType = document.getElementById('editActionType').value;
        const datePerformed = document.getElementById('editDatePerformed').value;
        const notes = document.getElementById('editNotes').value;

        if (!actionType || !datePerformed) {
            alert('Please fill out all required fields.');
            return;
        }

        try {
            const response = await fetch(`/lotInfo/${lotId}/actions/${actionId}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ actionType, datePerformed, notes })
            });

            if (response.ok) {
                const updatedAction = await response.json();
                const listItem = document.querySelector(`.delete-action[data-action-id="${actionId}"]`).closest('li');
                listItem.innerHTML = `
                    <strong>${updatedAction.actionType}</strong> on ${updatedAction.datePerformed}
                    <p><strong>Notes:</strong> ${updatedAction.notes}</p>
                    <button class="btn btn-warning btn-sm edit-action">Edit</button>
                    <button class="btn btn-danger btn-sm delete-action" data-action-id="${updatedAction.actionId}">Delete</button>
                `;
                bindEditButton(listItem, updatedAction);
                bindDeleteButton(listItem, updatedAction.actionId);

                alert('Action updated successfully!');
                $('#editActionModal').modal('hide');
            } else {
                alert('Error updating action.');
            }
        } catch (error) {
            console.error('Error:', error);
            alert('Error updating action.');
        }
    });

    // Bind delete functionality
    function bindDeleteButton(listItem, actionId) {
        const deleteButton = listItem.querySelector('.delete-action');
        deleteButton.addEventListener('click', function () {
            currentActionId = actionId; // Store the current action ID for deletion
            $('#deleteActionModal').modal('show'); // Show the delete confirmation modal
        });
    }

    // Confirm deletion
    const confirmDeleteButton = document.getElementById('confirmDeleteButton');
    confirmDeleteButton.addEventListener('click', async function () {
        if (currentActionId) {
            try {
                const response = await fetch(`/lotInfo/${lotId}/actions/${currentActionId}`, { method: 'DELETE' });
                if (response.ok) {
                    const listItem = document.querySelector(`.delete-action[data-action-id="${currentActionId}"]`).closest('li');
                    listItem.remove();
                    alert('Action deleted successfully!');
                } else {
                    alert('Error deleting action.');
                }
            } catch (error) {
                console.error('Error:', error);
                alert('Error deleting action.');
            } finally {
                $('#deleteActionModal').modal('hide'); // Hide the modal after action
                currentActionId = null; // Reset the action ID
            }
        }
    });


    // Fetch and display weather data from OpenWeather
    const weatherInfoContainer = document.getElementById('weatherInfo');
    const weatherBoard = document.getElementById('weatherBoard');
    const weatherIconImg = document.getElementById('weatherIconImg');
    const temperatureElem = document.getElementById('temperature');
    const conditionElem = document.getElementById('condition');
    const humidityElem = document.getElementById('humidity');
    const windSpeedElem = document.getElementById('windSpeed');

    async function fetchWeather() {
        if (!weatherBoard) {
            console.error("Weather board container is not found in the DOM.");
            return;
        }

        try {
            const response = await fetch(`/lotInfo/${lotId}/weather`); // Call the weather API endpoint
            if (response.ok) {
                const weatherData = await response.json();

                if (weatherData && weatherData.main && weatherData.weather && weatherData.weather[0]) {
                    const temp = weatherData.main.temp;
                    const condition = weatherData.weather[0].description;
                    const iconCode = weatherData.weather[0].icon; 
                    const humidity = weatherData.main.humidity;
                    const windSpeed = weatherData.wind.speed;

                    // Set weather icon provided by OpenWeather
                    weatherIconImg.src = `https://openweathermap.org/img/wn/${iconCode}@2x.png`;
                    weatherIconImg.style.display = 'block'; 

                    // Set weather details
                    temperatureElem.innerHTML = `<strong>Temperature:</strong> ${temp}°C`;
                    conditionElem.innerHTML = `<strong>Condition:</strong> ${condition}`;
                    humidityElem.innerHTML = `<strong>Humidity:</strong> ${humidity}%`;
                    windSpeedElem.innerHTML = `<strong>Wind Speed:</strong> ${windSpeed} m/s`;
                } else {
                    console.error("Unexpected weather data format:", weatherData);
                    weatherBoard.innerHTML = '<p class="text-danger">Invalid weather data received.</p>';
                }

            } else {
                console.error("Failed to fetch weather data:", response.status, response.statusText);
                weatherBoard.innerHTML = '<p class="text-danger">Failed to fetch weather data.</p>';
            }

        } catch (error) {
            console.error('Error fetching weather:', error);
            weatherBoard.innerHTML = '<p class="text-danger">Error fetching weather data.</p>';
        }
    }

    // Fetch weather data when the page loads
    fetchWeather();
});