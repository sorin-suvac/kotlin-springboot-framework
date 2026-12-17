#
# Copyright (c) 2026 Sorin Suvac
#
# Author: Sorin Suvac <suvacsorin@gmail.com>
#
# Permission is hereby granted, free of charge, to any person obtaining a copy
# of this software and associated documentation files (the "Software"), to use,
# copy, modify, and distribute the Software, subject to the following conditions:
#
# - The Software may not be sold or used for commercial purposes.
# - The above copyright notice and this permission notice shall be included in all
#   copies or substantial portions of the Software.
#
# THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
# IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
# FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
# AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
# LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
# OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
# SOFTWARE.

@all @api @pets
Feature: Pets

  Scenario: GET pet
    When I get pet with id "819145"
    Then the response code is 200
    And the pet is available

  Scenario: Create a new pet
    When I create a new pet
      | name | photoUrls                      | category | tags  | status    |
      | Luna | https://example.com/photo1.jpg | dog      | t1,t2 | available |
    Then the response code is 200
    And the response matches the pet
      | name | photoUrls                      | category | tags  | status    |
      | Luna | https://example.com/photo1.jpg | dog      | t1,t2 | available |
